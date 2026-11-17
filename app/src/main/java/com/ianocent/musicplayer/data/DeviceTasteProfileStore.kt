package com.ianocent.musicplayer.data

import android.content.Context
import android.provider.Settings
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import timber.log.Timber
import java.util.UUID

/**
 * Per-device music-taste profile, stored in Firebase Realtime Database (with a
 * local SharedPreferences mirror for offline use).
 *
 * Tracks play counts by genre (when a genre context is known), artist and song
 * so that different devices build their own taste model and the home/stream
 * fetch can be biased toward what this device's user actually plays.
 */
data class TasteProfile(
    val genreCounts: Map<String, Int> = emptyMap(),
    val artistCounts: Map<String, Int> = emptyMap(),
    val songCounts: Map<Long, Int> = emptyMap(),
    val updatedAt: Long = System.currentTimeMillis()
)

class DeviceTasteProfileStore(
    context: Context,
    private val prefs: android.content.SharedPreferences,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val deviceId: String = run {
        val androidId = Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
        if (!androidId.isNullOrBlank()) androidId else {
            val key = "device_taste_profile_uuid"
            prefs.getString(key, null) ?: UUID.randomUUID().toString().also {
                prefs.edit().putString(key, it).apply()
            }
        }
    }

    private val dbRef = FirebaseDatabase.getInstance()
        .getReference("devices")
        .child(deviceId)
        .child("taste_profile")

    private val prefsKey = "device_taste_profile_json"

    private val _profile = MutableStateFlow(loadLocal())
    val profile: StateFlow<TasteProfile> = _profile

    init {
        scope.launch(Dispatchers.IO) {
            ensureSignedIn()
            loadRemote()
        }
    }

    /** Records a play event for [song], optionally attributed to [genreHint]. */
    fun recordPlay(song: Song, genreHint: String?) {
        val current = _profile.value
        val genreCounts = current.genreCounts.toMutableMap()
        val artistCounts = current.artistCounts.toMutableMap()
        val songCounts = current.songCounts.toMutableMap()

        if (!genreHint.isNullOrBlank()) {
            genreCounts[genreHint] = (genreCounts[genreHint] ?: 0) + 1
        }
        val artist = song.artist.trim()
        if (artist.isNotBlank() && !artist.equals("Unknown Artist", ignoreCase = true)) {
            artistCounts[artist] = (artistCounts[artist] ?: 0) + 1
        }
        songCounts[song.id] = (songCounts[song.id] ?: 0) + 1

        val updated = TasteProfile(genreCounts, artistCounts, songCounts, System.currentTimeMillis())
        _profile.value = updated
        persistLocal(updated)

        scope.launch(Dispatchers.IO) {
            ensureSignedIn()
            try {
                Tasks.await<java.lang.Void>(dbRef.setValue(serialize(updated)))
            } catch (e: Exception) {
                Timber.w(e, "DeviceTasteProfileStore: failed to write profile")
            }
        }
    }

    fun topGenres(limit: Int): List<String> =
        _profile.value.genreCounts.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(limit)

    fun topArtists(limit: Int): List<String> =
        _profile.value.artistCounts.entries
            .sortedByDescending { it.value }
            .map { it.key }
            .take(limit)

    private fun loadLocal(): TasteProfile {
        val raw = prefs.getString(prefsKey, null) ?: return TasteProfile()
        return parse(raw)
    }

    private fun persistLocal(profile: TasteProfile) {
        scope.launch(Dispatchers.IO) {
            prefs.edit().putString(prefsKey, serialize(profile)).apply()
        }
    }

    private fun loadRemote() {
        try {
            val snapshot = Tasks.await<com.google.firebase.database.DataSnapshot>(dbRef.get())
            val raw = snapshot.getValue(String::class.java)
            if (!raw.isNullOrBlank()) {
                val remote = parse(raw)
                val merged = merge(_profile.value, remote)
                _profile.value = merged
                persistLocal(merged)
            }
        } catch (e: Exception) {
            Timber.w(e, "DeviceTasteProfileStore: failed to load remote profile")
        }
    }

    private fun merge(a: TasteProfile, b: TasteProfile): TasteProfile {
        fun mergeStringCounts(x: Map<String, Int>, y: Map<String, Int>): Map<String, Int> {
            val result = x.toMutableMap()
            for ((k, v) in y) result[k] = maxOf(result[k] ?: 0, v)
            return result
        }
        fun mergeLongCounts(x: Map<Long, Int>, y: Map<Long, Int>): Map<Long, Int> {
            val result = x.toMutableMap()
            for ((k, v) in y) result[k] = maxOf(result[k] ?: 0, v)
            return result
        }
        return TasteProfile(
            genreCounts = mergeStringCounts(a.genreCounts, b.genreCounts),
            artistCounts = mergeStringCounts(a.artistCounts, b.artistCounts),
            songCounts = mergeLongCounts(a.songCounts, b.songCounts),
            updatedAt = maxOf(a.updatedAt, b.updatedAt)
        )
    }

    private fun serialize(p: TasteProfile): String {
        val obj = JSONObject()
        val genres = JSONObject()
        p.genreCounts.forEach { (k, v) -> genres.put(k, v) }
        val artists = JSONObject()
        p.artistCounts.forEach { (k, v) -> artists.put(k, v) }
        val songs = JSONObject()
        p.songCounts.forEach { (k, v) -> songs.put(k.toString(), v) }
        obj.put("genres", genres)
        obj.put("artists", artists)
        obj.put("songs", songs)
        obj.put("updatedAt", p.updatedAt)
        return obj.toString()
    }

    private fun parse(raw: String): TasteProfile {
        return try {
            val obj = JSONObject(raw)
            val genreCounts = mutableMapOf<String, Int>()
            obj.optJSONObject("genres")?.keys()?.forEach { k ->
                genreCounts[k] = obj.getJSONObject("genres").optInt(k, 0)
            }
            val artistCounts = mutableMapOf<String, Int>()
            obj.optJSONObject("artists")?.keys()?.forEach { k ->
                artistCounts[k] = obj.getJSONObject("artists").optInt(k, 0)
            }
            val songCounts = mutableMapOf<Long, Int>()
            obj.optJSONObject("songs")?.keys()?.forEach { k ->
                k.toLongOrNull()?.let { id -> songCounts[id] = obj.getJSONObject("songs").optInt(k, 0) }
            }
            TasteProfile(
                genreCounts = genreCounts,
                artistCounts = artistCounts,
                songCounts = songCounts,
                updatedAt = obj.optLong("updatedAt", System.currentTimeMillis())
            )
        } catch (e: Exception) {
            Timber.w(e, "DeviceTasteProfileStore: failed to parse profile")
            TasteProfile()
        }
    }

    private fun ensureSignedIn() {
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            try {
                Tasks.await<com.google.firebase.auth.AuthResult>(auth.signInAnonymously())
            } catch (e: Exception) {
                Timber.w(e, "DeviceTasteProfileStore: anonymous sign-in failed")
            }
        }
    }
}