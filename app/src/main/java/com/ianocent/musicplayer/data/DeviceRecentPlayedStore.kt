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
import org.json.JSONArray
import timber.log.Timber
import java.util.UUID

/**
 * Per-device recently played stream songs, stored in Firebase Realtime Database.
 *
 * Keyed by the Android device id (with a persisted UUID fallback) so each device
 * keeps its own list and different devices never share recently played entries.
 */
class DeviceRecentPlayedStore(
    context: Context,
    private val prefs: android.content.SharedPreferences,
    private val scope: CoroutineScope
) {
    private val appContext = context.applicationContext

    private val deviceId: String = run {
        val androidId = Settings.Secure.getString(appContext.contentResolver, Settings.Secure.ANDROID_ID)
        if (!androidId.isNullOrBlank()) androidId else {
            val key = "device_recent_played_uuid"
            prefs.getString(key, null) ?: UUID.randomUUID().toString().also {
                prefs.edit().putString(key, it).apply()
            }
        }
    }

    private val dbRef = FirebaseDatabase.getInstance()
        .getReference("devices")
        .child(deviceId)
        .child("recently_played")

    private val prefsKey = "device_recent_played_json"

    private val _recentSongs = MutableStateFlow(loadLocal())
    val recentSongs: StateFlow<List<Song>> = _recentSongs

    init {
        scope.launch(Dispatchers.IO) {
            ensureSignedIn()
            try {
                val snapshot = Tasks.await<com.google.firebase.database.DataSnapshot>(dbRef.get())
                val raw = snapshot.getValue(String::class.java)
                val remote = parse(raw)
                // Prefer remote when available, but keep any locally cached entries
                // that have not yet synced (offline plays) so the UI stays populated.
                val merged = if (remote.isNotEmpty()) {
                    (remote + _recentSongs.value.filter { r -> remote.none { it.id == r.id } }).take(12)
                } else {
                    _recentSongs.value
                }
                _recentSongs.value = merged
                persistLocal(merged)
            } catch (e: Exception) {
                Timber.w(e, "DeviceRecentPlayedStore: failed to load recent list")
            }
        }
    }

    /** Records [song] as the most recently played stream song for this device. */
    fun recordPlayed(song: Song) {
        val updated = (listOf(song) + _recentSongs.value.filter { it.id != song.id }).take(12)
        _recentSongs.value = updated
        persistLocal(updated)
        scope.launch(Dispatchers.IO) {
            ensureSignedIn()
            try {
                val arr = JSONArray()
                updated.forEach { arr.put(SongStore.songToJson(it)) }
                Tasks.await<java.lang.Void>(dbRef.setValue(arr.toString()))
            } catch (e: Exception) {
                Timber.w(e, "DeviceRecentPlayedStore: failed to write recent list")
            }
        }
    }

    private fun loadLocal(): List<Song> {
        val raw = prefs.getString(prefsKey, null) ?: return emptyList()
        return parse(raw)
    }

    private fun persistLocal(songs: List<Song>) {
        scope.launch(Dispatchers.IO) {
            try {
                val arr = JSONArray()
                songs.forEach { arr.put(SongStore.songToJson(it)) }
                prefs.edit().putString(prefsKey, arr.toString()).apply()
            } catch (e: Exception) {
                Timber.w(e, "DeviceRecentPlayedStore: failed to persist local cache")
            }
        }
    }

    private fun ensureSignedIn() {
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser == null) {
            try {
                Tasks.await<com.google.firebase.auth.AuthResult>(auth.signInAnonymously())
            } catch (e: Exception) {
                Timber.w(e, "DeviceRecentPlayedStore: anonymous sign-in failed")
            }
        }
    }

    private fun parse(raw: String?): List<Song> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<Song>()
            for (i in 0 until arr.length()) {
                SongStore.jsonToSong(arr.optJSONObject(i))?.let { list.add(it) }
            }
            list.take(12)
        } catch (e: Exception) {
            Timber.w(e, "DeviceRecentPlayedStore: failed to parse recent list")
            emptyList()
        }
    }
}