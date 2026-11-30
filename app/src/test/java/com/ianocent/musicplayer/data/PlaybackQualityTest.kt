package com.ianocent.musicplayer.data

import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class PlaybackQualityTest {

    @Before
    fun reset() = PlaybackQuality.reset()

    @Test
    fun throughputMapsToTiers() {
        assertEquals(AudioQualityTier.HIGH, audioTierForThroughputKbps(500.0))
        assertEquals(AudioQualityTier.HIGH, audioTierForThroughputKbps(400.0))
        assertEquals(AudioQualityTier.MEDIUM, audioTierForThroughputKbps(399.9))
        assertEquals(AudioQualityTier.MEDIUM, audioTierForThroughputKbps(180.0))
        assertEquals(AudioQualityTier.LOW, audioTierForThroughputKbps(179.9))
    }

    @Test
    fun assignedTierWinsAndSessionIsFallback() {
        PlaybackQuality.setSessionTier(AudioQualityTier.MEDIUM)
        PlaybackQuality.assign("lowVideo", AudioQualityTier.LOW)

        assertEquals(AudioQualityTier.LOW, PlaybackQuality.tierFor("lowVideo"))
        assertEquals(AudioQualityTier.MEDIUM, PlaybackQuality.tierFor("unknown"))
        assertEquals(AudioQualityTier.MEDIUM, PlaybackQuality.tierFor(null))
    }

    @Test
    fun cacheKeySeparatesTiers() {
        assertEquals("abc|HIGH", streamCacheKey("abc", AudioQualityTier.HIGH))
    }
}
