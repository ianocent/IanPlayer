package com.ianocent.musicplayer.data

import com.google.android.gms.tasks.Tasks
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

/** Cached artwork/metadata entry shared across all devices. */
data class CachedArtEntry(
    val id: Long = 0L,
    val title: String = "",
    val artist: String = "",
    val album: String = "Unknown Album",
    val duration: Long = 0L,
    val uri: String = "",
    val isStream: Boolean = true,
    val remoteArtUrl: String? = null,
    val remoteId: String? = null,
    val source: String? = null,
    val isVideo: Boolean = false,
    val dateAdded: Long = 0L,
    val cachedAt: Long = System.currentTimeMillis()
) {
    fun toSong(): Song = Song(
        id = id,
        title = title,
        artist = artist,
        duration = duration,
        uri = android.net.Uri.parse(uri),
        album = album,
        isStream = isStream,
        remoteArtUrl = remoteArtUrl,
        dateAdded = dateAdded,
        remoteId = remoteId,
        source = source,
        isVideo = isVideo
    )

    companion object {
        fun fromSong(song: Song): CachedArtEntry = CachedArtEntry(
            id = song.id,
            title = song.title,
            artist = song.artist,
            album = song.album,
            duration = song.duration,
            uri = song.uri.toString(),
            isStream = song.isStream,
            remoteArtUrl = song.remoteArtUrl,
            remoteId = song.remoteId,
            source = song.source,
            isVideo = song.isVideo,
            dateAdded = song.dateAdded,
            cachedAt = System.currentTimeMillis()
        )
    }
}

/**
 * Shared global cache for stream album art / metadata in Firebase Realtime DB.
 * Entries older than [CACHE_TTL_MS] (6 months) are removed.
 */
class AlbumArtCacheStore(
    private val scope: CoroutineScope
) {
    private val root = FirebaseDatabase.getInstance().getReference("art_cache")
    private val cacheTtlMs = 6L * 30 * 24 * 60 * 60 * 1000L

    init {
        scope.launch(Dispatchers.IO) { cleanupExpired() }
    }

    fun cacheSong(song: Song) {
        if (!song.isStream) return
        scope.launch(Dispatchers.IO) {
            try {
                Tasks.await<java.lang.Void>(root.child(song.id.toString()).setValue(CachedArtEntry.fromSong(song)))
            } catch (e: Exception) {
                Timber.w(e, "AlbumArtCacheStore: failed to cache song ${song.id}")
            }
        }
    }

    suspend fun getCachedSong(id: Long): Song? {
        return try {
            val snapshot = Tasks.await<com.google.firebase.database.DataSnapshot>(root.child(id.toString()).get())
            val entry = snapshot.getValue(CachedArtEntry::class.java) ?: return null
            if (System.currentTimeMillis() - entry.cachedAt > cacheTtlMs) {
                root.child(id.toString()).removeValue()
                null
            } else {
                entry.toSong()
            }
        } catch (e: Exception) {
            Timber.w(e, "AlbumArtCacheStore: failed to read cached song $id")
            null
        }
    }

    private fun cleanupExpired() {
        val cutoff = System.currentTimeMillis() - cacheTtlMs
        try {
            val snapshot = Tasks.await<com.google.firebase.database.DataSnapshot>(root.orderByChild("cachedAt").endAt(cutoff.toDouble()).get())
            var removed = 0
            for (child in snapshot.children) {
                child.ref.removeValue()
                removed++
            }
            if (removed > 0) Timber.d("AlbumArtCacheStore: removed $removed expired entries")
        } catch (e: Exception) {
            Timber.w(e, "AlbumArtCacheStore: cleanup failed")
        }
    }
}