package com.ianocent.musicplayer.data

import java.util.concurrent.ConcurrentHashMap

/**
 * Audio quality tiers used for stream playback. The tier is chosen once per
 * Stream search from the measured network quality, then reused for every song
 * in that result list — including songs resolved later through tap, prefetch,
 * or an expired signed URL.
 */
enum class AudioQualityTier { LOW, MEDIUM, HIGH }

/**
 * Process-wide quality policy shared by the resolver and the player. Search
 * assigns tiers per YouTube video id; everything else falls back to the most
 * recent search's tier so playback stays consistent with the list it came from.
 */
object PlaybackQuality {

    private val tierByVideoId = ConcurrentHashMap<String, AudioQualityTier>()

    @Volatile
    var sessionTier: AudioQualityTier = AudioQualityTier.MEDIUM
        private set

    fun setSessionTier(tier: AudioQualityTier) {
        sessionTier = tier
    }

    fun assign(videoId: String?, tier: AudioQualityTier) {
        if (videoId.isNullOrBlank()) return
        tierByVideoId[videoId] = tier
    }

    fun assign(videoIds: Iterable<String?>, tier: AudioQualityTier) {
        for (videoId in videoIds) assign(videoId, tier)
    }

    /** Per-video assignment first, then the last measured search tier. */
    fun tierFor(videoId: String?): AudioQualityTier =
        videoId?.let { tierByVideoId[it] } ?: sessionTier

    internal fun reset() {
        tierByVideoId.clear()
        sessionTier = AudioQualityTier.MEDIUM
    }
}

/** Maps effective (post-safety-margin) throughput to an audio tier. */
internal fun audioTierForThroughputKbps(effectiveKbps: Double): AudioQualityTier = when {
    effectiveKbps >= 400.0 -> AudioQualityTier.HIGH
    effectiveKbps >= 180.0 -> AudioQualityTier.MEDIUM
    else -> AudioQualityTier.LOW
}

/** Cache key so one video's URL is never reused across quality tiers. */
internal fun streamCacheKey(videoId: String, tier: AudioQualityTier): String =
    "$videoId|${tier.name}"
