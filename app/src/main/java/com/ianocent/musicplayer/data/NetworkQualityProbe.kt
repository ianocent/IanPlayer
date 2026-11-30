package com.ianocent.musicplayer.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

/**
 * One-shot network quality probe run once per Stream search.
 *
 * Downloads a small YouTube CDN asset and derives an audio tier from the
 * observed throughput. The result decides the quality for the whole result
 * list; nothing re-probes during playback.
 */
class NetworkQualityProbe(context: Context) {

    private val appContext = context.applicationContext

    suspend fun measure(): AudioQualityTier = withContext(Dispatchers.IO) {
        if (!hasValidatedNetwork()) {
            Timber.d("NetworkQualityProbe: no validated network -> LOW")
            return@withContext AudioQualityTier.LOW
        }

        try {
            val sample = downloadProbeSample()
            if (sample == null) {
                // Network is reachable but the probe asset was unavailable; do
                // not punish the user with LOW on an unrelated HTTP failure.
                Timber.d("NetworkQualityProbe: probe asset unavailable -> MEDIUM")
                return@withContext AudioQualityTier.MEDIUM
            }
            val tier = classifyProbe(sample.first, sample.second)
            Timber.d("NetworkQualityProbe: ${sample.first}B in ${sample.second}ms -> $tier")
            tier
        } catch (e: IOException) {
            Timber.d("NetworkQualityProbe: IO failure -> LOW (${e.message})")
            AudioQualityTier.LOW
        } catch (e: Exception) {
            Timber.w(e, "NetworkQualityProbe: unexpected failure -> MEDIUM")
            AudioQualityTier.MEDIUM
        }
    }

    private fun hasValidatedNetwork(): Boolean {
        val manager = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = manager.activeNetwork ?: return false
        val capabilities = manager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /** Returns (bytesRead, elapsedMs), or null when the HTTP response was not usable. */
    private fun downloadProbeSample(): Pair<Long, Long>? {
        val connection = URL(PROBE_URL).openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.setRequestProperty("User-Agent", PROBE_USER_AGENT)
        connection.connectTimeout = PROBE_TIMEOUT_MS
        connection.readTimeout = PROBE_TIMEOUT_MS
        connection.instanceFollowRedirects = true

        val startedAtNs = System.nanoTime()
        try {
            if (connection.responseCode != HTTP_OK) return null

            var total = 0L
            connection.inputStream.use { input ->
                val buffer = ByteArray(BUFFER_BYTES)
                while (total < MAX_PROBE_BYTES) {
                    val remaining = (MAX_PROBE_BYTES - total).coerceAtMost(buffer.size.toLong()).toInt()
                    val read = input.read(buffer, 0, remaining)
                    if (read < 0) break
                    total += read
                }
            }

            val elapsedMs = (System.nanoTime() - startedAtNs) / 1_000_000L
            if (total <= 0L || elapsedMs <= 0L) return null
            return total to elapsedMs
        } finally {
            connection.disconnect()
        }
    }

    private companion object {
        // Stable, public YouTube CDN thumbnail (~100-150 KB) from the same CDN
        // family that serves media; no auth, no query signature needed.
        const val PROBE_URL = "https://i.ytimg.com/vi/aqz-KE-bpKQ/maxresdefault.jpg"
        const val PROBE_USER_AGENT = "IanPlayer/network-probe"
        const val PROBE_TIMEOUT_MS = 2_500
        const val MAX_PROBE_BYTES = 160_000L
        const val BUFFER_BYTES = 16 * 1024
        const val HTTP_OK = 200
    }
}

/**
 * Classifies a probe sample. Throughput is discounted by a safety margin:
 * burst speed from a short download is not the sustained speed audio playback
 * needs.
 */
internal fun classifyProbe(bytes: Long, elapsedMs: Long): AudioQualityTier {
    if (bytes <= 0L || elapsedMs <= 0L) return AudioQualityTier.LOW
    val rawKbps = bytes * 8.0 / elapsedMs
    return audioTierForThroughputKbps(rawKbps * PROBE_SAFETY_FACTOR)
}

private const val PROBE_SAFETY_FACTOR = 0.7
