package com.ianocent.musicplayer.data

import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AudioFormatSelectorTest {

    private fun formats(vararg bitrates: Int): JSONObject {
        val array = JSONArray()
        bitrates.forEachIndexed { i, bitrate ->
            array.put(JSONObject().apply {
                put("mimeType", if (i % 2 == 0) "audio/webm; codecs=opus" else "audio/mp4; codecs=mp4a.40.2")
                put("bitrate", bitrate)
                put("url", "https://cdn/$bitrate")
            })
        }
        return JSONObject().put(
            "streamingData",
            JSONObject().put("adaptiveFormats", array)
        )
    }

    @Test
    fun lowCapsAt96k() {
        val picked = AudioFormatSelector.pickForTier(
            formats(50_000, 70_000, 128_000, 160_000, 256_000),
            AudioQualityTier.LOW
        )
        assertEquals(70_000, picked!!.optInt("bitrate"))
    }

    @Test
    fun mediumCapsAt192k() {
        val picked = AudioFormatSelector.pickForTier(
            formats(50_000, 70_000, 128_000, 160_000, 256_000),
            AudioQualityTier.MEDIUM
        )
        assertEquals(160_000, picked!!.optInt("bitrate"))
    }

    @Test
    fun highKeepsBestOpus() {
        val picked = AudioFormatSelector.pickForTier(
            formats(50_000, 70_000, 128_000, 160_000, 256_000),
            AudioQualityTier.HIGH
        )
        assertEquals(256_000, picked!!.optInt("bitrate"))
    }

    @Test
    fun noFormatUnderCapFallsBackToLowest() {
        val picked = AudioFormatSelector.pickForTier(
            formats(128_000, 256_000),
            AudioQualityTier.LOW
        )
        assertEquals(128_000, picked!!.optInt("bitrate"))
    }
}
