package com.ianocent.musicplayer.data

import org.json.JSONObject

/**
 * Pure audio-format selection. Split out of [YTMusicRepository] so the tier
 * rules are testable without network, Room, or Android player state.
 */
internal object AudioFormatSelector {

    private const val MEDIUM_MAX_BITRATE = 192_000
    private const val LOW_MAX_BITRATE = 96_000

    /** Best adaptive audio format: opus > mp4a, higher bitrate, quality-label boost. */
    fun pickBest(json: JSONObject): JSONObject? {
        val formats = audioFormats(json) ?: return null
        return formats.maxByOrNull(::score)
    }

    /**
     * Picks the best audio format that fits the tier's bandwidth budget. When
     * nothing fits the cap (e.g. an upload only offers 128 kbps), the lowest
     * available format is used instead of failing playback.
     */
    fun pickForTier(json: JSONObject, tier: AudioQualityTier): JSONObject? {
        if (tier == AudioQualityTier.HIGH) return pickBest(json)

        val formats = audioFormats(json) ?: return null
        val cap = when (tier) {
            AudioQualityTier.LOW -> LOW_MAX_BITRATE
            AudioQualityTier.MEDIUM -> MEDIUM_MAX_BITRATE
            AudioQualityTier.HIGH -> Int.MAX_VALUE
        }
        val underCap = formats.filter { it.optInt("bitrate", 0) in 1..cap }
        if (underCap.isEmpty()) {
            return formats.minByOrNull { it.optInt("bitrate", 0) }
        }
        // Highest bitrate under the cap; opus wins ties because it sounds
        // better at the same bitrate.
        return underCap.maxWithOrNull(
            compareBy<JSONObject> { it.optInt("bitrate", 0) }
                .thenBy { if (isOpus(it)) 1 else 0 }
        )
    }

    private fun audioFormats(json: JSONObject): List<JSONObject>? {
        val array = json.optJSONObject("streamingData")
            ?.optJSONArray("adaptiveFormats")
            ?: return null
        return (0 until array.length())
            .mapNotNull { array.optJSONObject(it) }
            .filter { it.optString("mimeType", "").startsWith("audio/") }
            .ifEmpty { null }
    }

    private fun isOpus(format: JSONObject): Boolean =
        format.optString("mimeType", "").contains("opus")

    private fun score(format: JSONObject): Int {
        val bitrate = format.optInt("bitrate", 0)
        val audioQuality = format.optString("audioQuality", "AUDIO_QUALITY_LOW")
        val qualityScore = when {
            isOpus(format) && bitrate >= 250_000 -> 4000 + bitrate
            isOpus(format) -> 3000 + bitrate
            bitrate >= 250_000 -> 2000 + bitrate
            else -> bitrate
        }
        val qualityBoost = when (audioQuality) {
            "AUDIO_QUALITY_HIGH" -> 500
            "AUDIO_QUALITY_MEDIUM" -> 200
            else -> 0
        }
        return qualityScore + qualityBoost
    }
}
