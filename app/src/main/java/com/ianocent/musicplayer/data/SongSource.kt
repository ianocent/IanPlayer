package com.ianocent.musicplayer.data

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Provider tags carried by [Song]. The set of stream providers is open; add a
 * constant plus a [StreamResolver] adapter here when a new provider lands.
 */
object StreamSources {
    const val YOUTUBE = "youtube"
    const val TIDAL = "tidal"

    /**
     * URI scheme emitted for YouTube songs whose stream URL has not been
     * resolved yet. Private convention of the resolution path: no code outside
     * this file should interpret it directly — use [needsResolution].
     */
    const val PLACEHOLDER_PREFIX = "ytmusic://placeholder/"

    /**
     * URI scheme emitted for Tidal search results before an authenticated
     * stream URL exists. Interpretation stays here.
     */
    const val TIDAL_PLACEHOLDER_PREFIX = "tidal://"

    /** Builds the canonical unresolved URI for a YouTube video id. */
    fun placeholderUri(videoId: String): Uri = Uri.parse("$PLACEHOLDER_PREFIX$videoId")

    /**
     * True when the song must go through stream resolution before playback or
     * download. Legacy persisted songs carry no [Song.source]; their placeholder
     * URI identifies them.
     */
    fun needsResolution(song: Song): Boolean =
        song.isStream && song.uri.toString().startsWith(PLACEHOLDER_PREFIX)

    /**
     * True when a signed media URL's `expire` epoch (googlevideo convention) has
     * already passed. URLs without `expire` are always considered fresh. Lets
     * the playback path re-resolve stale URLs instead of replaying a dead one.
     */
    fun isSignedUrlExpired(url: String): Boolean {
        val match = Regex("[?&]expire=(\\d+)").find(url) ?: return false
        val expireEpochSeconds = match.groupValues[1].toLongOrNull() ?: return false
        return expireEpochSeconds * 1000L < System.currentTimeMillis() + 60_000L
    }

    /** True when the song belongs to the Tidal provider by tag or placeholder scheme. */
    fun isTidalSong(song: Song): Boolean =
        song.source == TIDAL || song.uri.toString().startsWith(TIDAL_PLACEHOLDER_PREFIX)
}

/**
 * Port for turning an unresolved Song into a playable/downloadable URL.
 * Two production adapters exist (YouTube, Tidal), which makes the seam real.
 */
interface StreamResolver {
    /** The [StreamSources] constant this resolver handles, or null for any/legacy. */
    val sourceId: String?

    suspend fun resolveStreamUrl(
        song: Song,
        highPriority: Boolean = false,
        tier: AudioQualityTier? = null
    ): String?
}

class YouTubeStreamResolver(
    private val repository: YTMusicRepository
) : StreamResolver {
    override val sourceId: String? = StreamSources.YOUTUBE

    override suspend fun resolveStreamUrl(
        song: Song,
        highPriority: Boolean,
        tier: AudioQualityTier?
    ): String? = repository.resolveStreamUrl(song, highPriority = highPriority, tier = tier)
}

/**
 * Tidal tracks require auth for direct stream URLs, which the app does not
 * hold; the adapter therefore resolves the same track on YouTube. It keeps its
 * own [sourceId] so Tidal-tagged songs route here instead of the default.
 */
class TidalStreamResolver(
    private val youtubeFallback: StreamResolver,
    private val youtubeSearch: suspend (String) -> List<Song>
) : StreamResolver {
    override val sourceId: String? = StreamSources.TIDAL

    override suspend fun resolveStreamUrl(
        song: Song,
        highPriority: Boolean,
        tier: AudioQualityTier?
    ): String? {
        val query = "${song.artist} - ${song.title}"
        val matches = youtubeSearch(query)
        val bestMatch = matches.firstOrNull() ?: return null
        return youtubeFallback.resolveStreamUrl(bestMatch, highPriority, tier)
    }
}

/** Routes each Song to the resolver matching its provider tag. */
class StreamResolvers(adapters: List<StreamResolver>) {
    private val bySource: Map<String, StreamResolver> =
        adapters.filter { it.sourceId != null }.associateBy { it.sourceId!! }

    private val default: StreamResolver? = adapters.firstOrNull { it.sourceId == null }
        ?: bySource[StreamSources.YOUTUBE]

    fun resolverFor(song: Song): StreamResolver? =
        song.source?.let { bySource[it] } ?: default

    suspend fun resolve(
        song: Song,
        highPriority: Boolean = false,
        tier: AudioQualityTier? = null
    ): String? = withContext(Dispatchers.IO) {
        resolverFor(song)?.resolveStreamUrl(song, highPriority, tier)
    }

    /**
     * The one eager-resolution policy, shared by every caller (trending,
     * search results, prefetch): filter to unresolved songs, dedupe against
     * [attempted], stagger requests so the network isn't flooded, resolve each
     * through the port, and hand the resolved [Song] back via [onResolved].
     * Suspends until every launched resolution finishes.
     */
    suspend fun preResolve(
        songs: List<Song>,
        limit: Int,
        staggerMs: Long,
        attempted: MutableSet<Long>,
        onResolved: suspend (Song) -> Unit,
        tier: AudioQualityTier? = null,
        onFailed: (List<Song>) -> Unit = {}
    ) = coroutineScope {
        val failedSongs = java.util.Collections.synchronizedList(mutableListOf<Song>())
        for (song in songs.take(limit)) {
            if (!StreamSources.needsResolution(song)) continue
            if (!attempted.add(song.id)) continue

            delay(staggerMs)

            launch {
                try {
                    val url = resolve(song, tier = tier)
                    if (url != null && !StreamSources.needsResolution(song.copy(uri = Uri.parse(url)))) {
                        onResolved(song.copy(uri = Uri.parse(url)))
                    } else {
                        failedSongs.add(song)
                    }
                } catch (_: Exception) {
                    failedSongs.add(song)
                }
            }
        }
        if (failedSongs.isNotEmpty()) onFailed(failedSongs.toList())
    }
}
