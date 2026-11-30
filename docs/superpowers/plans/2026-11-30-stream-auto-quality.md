# Stream Auto-Quality Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Search tab Stream mengukur kualitas jaringan sekali, lalu semua lagu dari hasil search itu diputar pada tier audio yang cocok (LOW/MEDIUM/HIGH) tanpa pilihan manual.

**Architecture:** Probe kecil dijalankan paralel dengan search; hasilnya disimpan sebagai `sessionTier` dan di-assign per `videoId`. Resolver memilih format audio sesuai tier dan cache URL dipisah per tier. Player hanya menerima URL yang sudah sesuai; tidak ada perubahan playback adaptif.

**Tech Stack:** Kotlin, Media3/ExoPlayer, Room, OkHttp-free (`HttpURLConnection`), JUnit + Robolectric.

**Spec:** `docs/superpowers/specs/2026-11-30-stream-auto-quality-design.md`

## Global Constraints

- User melarang `git commit`/`git push` dan `assemble`/build Gradle. Semua task berhenti di level kode + review; test ditulis tapi tidak dijalankan otomatis di sesi ini.
- Tanpa UI atau setting kualitas baru.
- Tier hanya ditentukan saat search; tidak ada adaptasi di tengah lagu.
- Output tier: `LOW`, `MEDIUM`, `HIGH`.
- Mapping throughput efektif: `>= 400 kbps` HIGH, `>= 180 kbps` MEDIUM, sisanya LOW.
- Cap bitrate: HIGH = perilaku sekarang, MEDIUM `<= 192_000`, LOW `<= 96_000`.
- Cache key wajib memuat tier.

## Review Focus

- Search tidak boleh lebih lambat terasa: probe paralel, list tetap muncul via `onPartial`; hanya pre-resolve menunggu probe.
- Sinyal hilang total (airplane/offline): search gagal, tapi jika ada hasil lama yang diputar, tier harus LOW, bukan HIGH.
- Format audio tanpa varian di bawah cap (mis. hanya 128k): resolver harus tetap memilih format terendah yang ada, bukan gagal.
- URL cache lama tanpa tier: setelah upgrade, tidak boleh dipakai untuk tier lain.
- Lagu dari list lama yang di-resolve belakangan (tap/prefetch/expired) harus tetap memakai tier list asalnya.

---

### Task 1: Tier model, policy, dan mapping throughput

**Files:**
- Create: `app/src/main/java/com/ianocent/musicplayer/data/PlaybackQuality.kt`
- Test: `app/src/test/java/com/ianocent/musicplayer/data/PlaybackQualityTest.kt`

**Interfaces:**
- Produces:
  - `enum class AudioQualityTier { LOW, MEDIUM, HIGH }`
  - `object PlaybackQuality`
    - `@Volatile var sessionTier: AudioQualityTier` (private set)
    - `fun setSessionTier(tier: AudioQualityTier)`
    - `fun assign(videoId: String?, tier: AudioQualityTier)`
    - `fun assign(videoIds: Iterable<String?>, tier: AudioQualityTier)`
    - `fun tierFor(videoId: String?): AudioQualityTier`
    - `internal fun reset()`
  - `internal fun audioTierForThroughputKbps(effectiveKbps: Double): AudioQualityTier`
  - `internal fun streamCacheKey(videoId: String, tier: AudioQualityTier): String`

- [ ] **Step 1: Write the failing test**

```kotlin
package com.ianocent.musicplayer.data

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PlaybackQualityTest {
    @Before fun reset() = PlaybackQuality.reset()

    @Test fun throughputMapsToTiers() {
        assertEquals(AudioQualityTier.HIGH, audioTierForThroughputKbps(500.0))
        assertEquals(AudioQualityTier.HIGH, audioTierForThroughputKbps(400.0))
        assertEquals(AudioQualityTier.MEDIUM, audioTierForThroughputKbps(399.9))
        assertEquals(AudioQualityTier.MEDIUM, audioTierForThroughputKbps(180.0))
        assertEquals(AudioQualityTier.LOW, audioTierForThroughputKbps(179.9))
    }

    @Test fun assignedTierWinsAndSessionIsFallback() {
        PlaybackQuality.setSessionTier(AudioQualityTier.MEDIUM)
        PlaybackQuality.assign("lowVideo", AudioQualityTier.LOW)

        assertEquals(AudioQualityTier.LOW, PlaybackQuality.tierFor("lowVideo"))
        assertEquals(AudioQualityTier.MEDIUM, PlaybackQuality.tierFor("unknown"))
        assertEquals(AudioQualityTier.MEDIUM, PlaybackQuality.tierFor(null))
    }

    @Test fun cacheKeySeparatesTiers() {
        assertEquals(
            "abc|HIGH",
            streamCacheKey("abc", AudioQualityTier.HIGH)
        )
    }
}
```

- [ ] **Step 2: Implement `PlaybackQuality.kt`**

Use `ConcurrentHashMap<String, AudioQualityTier>`. `assign(Iterable)` skips null/blank ids. `tierFor` order: per-video assignment, then `sessionTier`, then `MEDIUM` default.

- [ ] **Step 3: Static check**

Read the file once; confirm mapping constants `400.0` and `180.0` match the spec and `reset()` clears both the map and `sessionTier`.

---

### Task 2: Probe kualitas jaringan

**Files:**
- Modify: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/ianocent/musicplayer/data/NetworkQualityProbe.kt`
- Test: `app/src/test/java/com/ianocent/musicplayer/data/NetworkQualityProbeTest.kt`

**Interfaces:**
- Consumes: `audioTierForThroughputKbps`, `AudioQualityTier`
- Produces:
  - `class NetworkQualityProbe(context: Context)`
  - `suspend fun measure(): AudioQualityTier`
  - `internal fun classifyProbe(bytes: Long, elapsedMs: Long): AudioQualityTier`

- [ ] **Step 1: Add permission**

Add `<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />` next to `INTERNET`.

- [ ] **Step 2: Write the failing test**

```kotlin
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class NetworkQualityProbeTest {
    @Test fun probeClassificationAppliesSafetyMargin() {
        // 128 KB in 1.0 s = ~1048 kbps raw, ~734 effective -> HIGH
        assertEquals(AudioQualityTier.HIGH, classifyProbe(128 * 1024L, 1_000L))
        // 128 KB in 4.0 s = ~262 kbps raw, ~183 effective -> MEDIUM
        assertEquals(AudioQualityTier.MEDIUM, classifyProbe(128 * 1024L, 4_000L))
        // 64 KB in 5.0 s = ~104 kbps raw, ~73 effective -> LOW
        assertEquals(AudioQualityTier.LOW, classifyProbe(64 * 1024L, 5_000L))
    }

    @Test fun noValidatedNetworkIsLow() {
        // Shadow ConnectivityManager default has no validated network.
        assertEquals(AudioQualityTier.LOW, NetworkQualityProbe(RuntimeEnvironment.getApplication()).measure())
    }
}
```

- [ ] **Step 3: Implement probe**

- `measure()` runs on `Dispatchers.IO`.
- `hasValidatedNetwork()`: `ConnectivityManager.activeNetwork` + `NetworkCapabilities` requiring `NET_CAPABILITY_INTERNET` and `NET_CAPABILITY_VALIDATED`.
- Probe URL: fixed YouTube thumbnail CDN asset, e.g. `https://i.ytimg.com/vi/aqz-KE-bpKQ/maxresdefault.jpg`. Read at most 160_000 bytes.
- `connectTimeout = 2500`, `readTimeout = 2500`.
- HTTP non-200 → return `AudioQualityTier.MEDIUM` (network alive, probe asset unavailable).
- `IOException`/timeout → `AudioQualityTier.LOW`.
- `classifyProbe(bytes, elapsedMs)`: `rawKbps = bytes * 8.0 / elapsedMs`, multiply by `0.7`, call `audioTierForThroughputKbps`.
- Guard `elapsedMs <= 0` or `bytes <= 0` → `LOW`.

- [ ] **Step 4: Static check**

Confirm no main-thread network access (`withContext(Dispatchers.IO)`), both timeouts set, and the method returns within ~2.5 s worst case.

---

### Task 3: Pemilihan format audio per tier

**Files:**
- Create: `app/src/main/java/com/ianocent/musicplayer/data/AudioFormatSelector.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/YTMusicRepository.kt`
- Test: `app/src/test/java/com/ianocent/musicplayer/data/AudioFormatSelectorTest.kt`

**Interfaces:**
- Consumes: `AudioQualityTier`
- Produces:
  - `internal object AudioFormatSelector`
    - `fun pickBest(json: JSONObject): JSONObject?`
    - `fun pickForTier(json: JSONObject, tier: AudioQualityTier): JSONObject?`
- Repository keeps its public surface for callers.

- [ ] **Step 1: Write the failing test**

```kotlin
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AudioFormatSelectorTest {
    private fun formats(vararg bitrates: Int): JSONObject {
        val array = JSONArray()
        bitrates.forEachIndexed { i, br ->
            array.put(JSONObject().apply {
                put("mimeType", if (i % 2 == 0) "audio/webm; codecs=opus" else "audio/mp4; codecs=mp4a.40.2")
                put("bitrate", br)
                put("url", "https://cdn/$br")
            })
        }
        return JSONObject().put("streamingData", JSONObject().put("adaptiveFormats", array))
    }

    @Test fun lowCapsAt96k() {
        val picked = AudioFormatSelector.pickForTier(formats(50_000, 70_000, 128_000, 160_000, 256_000), AudioQualityTier.LOW)
        assertEquals(70_000, picked!!.optInt("bitrate"))
    }

    @Test fun mediumCapsAt192k() {
        val picked = AudioFormatSelector.pickForTier(formats(50_000, 70_000, 128_000, 160_000, 256_000), AudioQualityTier.MEDIUM)
        assertEquals(160_000, picked!!.optInt("bitrate"))
    }

    @Test fun highKeepsBestOpus() {
        val picked = AudioFormatSelector.pickForTier(formats(50_000, 70_000, 128_000, 160_000, 256_000), AudioQualityTier.HIGH)
        assertEquals(160_000, picked!!.optInt("bitrate"))
    }

    @Test fun noFormatUnderCapFallsBackToLowest() {
        val picked = AudioFormatSelector.pickForTier(formats(128_000, 256_000), AudioQualityTier.LOW)
        assertEquals(128_000, picked!!.optInt("bitrate"))
    }
}
```

- [ ] **Step 2: Implement `AudioFormatSelector`**

Move existing `pickBestAudioFormat` scoring logic into `pickBest(json)`. Add `pickForTier`:
- `HIGH` → `pickBest(json)`.
- `MEDIUM`/`LOW` → collect audio formats, filter `bitrate <= cap`, choose max bitrate; if the filtered list is empty, choose the format with the minimum bitrate among all audio formats. When bitrates tie, prefer MIME containing `opus`.
- Cap constants: MEDIUM `192_000`, LOW `96_000`.

- [ ] **Step 3: Point `YTMusicRepository` at the selector**

- Replace `pickBestAudioFormat` body with a call to `AudioFormatSelector.pickBest(json)`, or delete it and update `::pickBestAudioFormat` default selector references to `AudioFormatSelector::pickBest`.
- Keep video format selectors untouched.

- [ ] **Step 4: Static check**

Confirm `pickForTier` never returns null when at least one audio format exists, and that HIGH behavior is byte-for-byte the old score formula.

---

### Task 4: Resolver & cache sadar tier

**Files:**
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/YTMusicRepository.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/SongSource.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/CachedStreamUrl.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/StreamCacheDao.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/data/AppDatabase.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/viewmodel/MusicViewModel.kt`
- Test: `app/src/test/java/com/ianocent/musicplayer/data/StreamCacheKeyTest.kt`

**Interfaces:**
- Consumes: `PlaybackQuality`, `streamCacheKey`, `AudioFormatSelector`, `AudioQualityTier`
- Produces:
  - `YTMusicRepository.resolveStreamUrl(song: Song, highPriority: Boolean = false, allowSearchFallback: Boolean = true, tier: AudioQualityTier? = null): String?`
  - `StreamResolver.resolveStreamUrl(song: Song, highPriority: Boolean = false, tier: AudioQualityTier? = null): String?`
  - `StreamResolvers.resolve(song: Song, highPriority: Boolean = false, tier: AudioQualityTier? = null): String?`
  - `StreamResolvers.preResolve(..., tier: AudioQualityTier? = null, ...)`

- [ ] **Step 1: Update entity and DAO**

`CachedStreamUrl`:
```kotlin
@Entity(tableName = "cached_stream_urls", primaryKeys = ["videoId", "tier"])
data class CachedStreamUrl(
    val videoId: String,
    val tier: String,
    val url: String,
    val resolvedAtMs: Long,
    val expiresAtMs: Long
)
```
DAO: `getById(videoId: String, tier: String)`. Bump `AppDatabase` version to 4; destructive migration already configured.

- [ ] **Step 2: Thread tier through the resolver port and adapters**

- `StreamResolver.resolveStreamUrl` and its overrides gain `tier: AudioQualityTier? = null`.
- `TidalStreamResolver` forwards `tier` to the YouTube fallback.
- `StreamResolvers.resolve` forwards `tier`.
- `preResolve` gains `tier: AudioQualityTier? = null` and passes it to `resolve`.

- [ ] **Step 3: Implement tier-aware resolution in `YTMusicRepository`**

- Compute `effectiveTier = tier ?: PlaybackQuality.tierFor(videoId)`.
- If `tier != null`, call `PlaybackQuality.assign(videoId, tier)`.
- In-memory cache: key `streamCacheKey(videoId, effectiveTier)`.
- Room cache: `streamCacheDao.getById(videoId, effectiveTier.name)`; insert with `tier = effectiveTier.name`.
- Stream fetch: `fetchViaInnerTube(videoId) { json -> AudioFormatSelector.pickForTier(json, effectiveTier) }`.
- `resolveViaSearchFallback` must pass `tier = effectiveTier` to recursive `resolveStreamUrl` calls so the fallback stays on the same tier.
- `clearStreamCache(videoId)`: remove all in-memory keys starting with `"$videoId|"`; null still clears everything.

- [ ] **Step 4: Write cache-key test**

```kotlin
@Test fun cacheKeyIncludesTierName() {
    assertEquals("abc|MEDIUM", streamCacheKey("abc", AudioQualityTier.MEDIUM))
    assertNotEquals(
        streamCacheKey("abc", AudioQualityTier.LOW),
        streamCacheKey("abc", AudioQualityTier.HIGH)
    )
}
```

- [ ] **Step 5: Static check**

`rg` (or read) every `resolveStreamUrl(` / `.resolve(` call site and confirm no caller passes arguments positionally in a way that now binds `tier` incorrectly. Confirm Room entity, DAO, and database version all agree.

---

### Task 5: Probe di Stream search + wiring ViewModel

**Files:**
- Modify: `app/src/main/java/com/ianocent/musicplayer/viewmodel/StreamSearchController.kt`
- Modify: `app/src/main/java/com/ianocent/musicplayer/viewmodel/MusicViewModel.kt`

**Interfaces:**
- Consumes: `NetworkQualityProbe`, `PlaybackQuality`, `AudioQualityTier`, `StreamResolvers.preResolve(..., tier)`
- Produces: `onSearchSettled: (String, AudioQualityTier) -> Unit`

- [ ] **Step 1: Probe in `StreamSearchController`**

- Constructor adds `private val networkQualityProbe: NetworkQualityProbe`.
- Change callback to `(String, AudioQualityTier) -> Unit` with default `{ _, _ -> }`.
- Inside the debounced search job, launch `val tierDeferred = async { networkQualityProbe.measure() }` in parallel with the provider searches.
- On success path (not `ParsingFailed`): `val tier = tierDeferred.await()`; `PlaybackQuality.setSessionTier(tier)`; `PlaybackQuality.assign(_allResults.value.mapNotNull { it.remoteId }, tier)`; `onSearchSettled(rawQuery, tier)`.
- On `ParsingFailed` + empty Tidal: cancel `tierDeferred` and keep current `parsingFailed` behavior.

- [ ] **Step 2: Wire `MusicViewModel`**

- Add `private val networkQualityProbe = NetworkQualityProbe(application.applicationContext)` and pass it to `StreamSearchController`.
- `onSearchSettled = { query, tier -> recordStreamSearch(query); preResolveSearchResults(tier) }`.
- `preResolveSearchResults(tier: AudioQualityTier)` passes `tier = tier` into `streamResolvers.preResolve`.
- Leave `preResolveTrending()` unchanged (passes null → session tier).

- [ ] **Step 3: Static check**

Confirm the probe runs only after the 400 ms debounce, is cancelled with the search job, and that `onSearchSettled` fires only once per settled search.

---

### Task 6: Final review

**Files:** none new.

- [ ] **Step 1: Trace one song end to end**

From `StreamSearchController.query` → probe tier → `onSearchSettled` → `preResolveSearchResults(tier)` → `StreamResolvers.preResolve` → `YouTubeStreamResolver.resolveStreamUrl(tier)` → `AudioFormatSelector.pickForTier` → tier-keyed cache → `Song.uri`.

- [ ] **Step 2: Trace a late tap**

Song beyond the pre-resolved 40: `PlayerGateway.resolveIfNeeded` → `streamResolvers.resolve(song)` → `PlaybackQuality.tierFor(remoteId)` returns the list tier → same selector/cache path.

- [ ] **Step 3: Confirm constraints**

No git commands run, no Gradle build run, no UI changes, no mid-playback tier changes, video mode untouched.

## Manual test checklist (user)

- Pesawat/offline → search gagal; putar lagu dari list lama → harus LOW dan tetap berbunyi bila jaringan kembali.
- Sinyal lemah (di mobil) → cari lagu → semua lagu list itu main tanpa stall berat.
- Wi-Fi kencang → search → kualitas HIGH seperti sebelumnya.
- Pindah list (search baru dengan sinyal berbeda) → lagu dari list baru mengikuti tier baru.
