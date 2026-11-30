package com.ianocent.musicplayer.data

import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkQualityProbeTest {

    @Test
    fun probeClassificationAppliesSafetyMargin() {
        // 128 KB in 1.0 s = ~1048 kbps raw, ~734 effective -> HIGH
        assertEquals(AudioQualityTier.HIGH, classifyProbe(128 * 1024L, 1_000L))
        // 128 KB in 4.0 s = ~262 kbps raw, ~183 effective -> MEDIUM
        assertEquals(AudioQualityTier.MEDIUM, classifyProbe(128 * 1024L, 4_000L))
        // 64 KB in 5.0 s = ~104 kbps raw, ~73 effective -> LOW
        assertEquals(AudioQualityTier.LOW, classifyProbe(64 * 1024L, 5_000L))
    }

    @Test
    fun emptyOrInstantSampleIsLow() {
        assertEquals(AudioQualityTier.LOW, classifyProbe(0L, 1_000L))
        assertEquals(AudioQualityTier.LOW, classifyProbe(1_000L, 0L))
    }
}
