package com.ianocent.musicplayer.data

import androidx.room.Entity

@Entity(tableName = "cached_stream_urls", primaryKeys = ["videoId", "tier"])
data class CachedStreamUrl(
    val videoId: String,
    // AudioQualityTier.name — URLs are resolved per tier, so one row never
    // serves a different quality band than the one it was fetched for.
    val tier: String,
    val url: String,
    val resolvedAtMs: Long,
    // Diparse dari param 'expire=' di URL googlevideo kalau ada (paling akurat).
    // Kalau gak ketemu (misal dari fallback Invidious), pakai fallback TTL 5 jam
    // dari resolvedAtMs — nilai ini dihitung SEKALI saat insert, bukan tiap query.
    val expiresAtMs: Long
)
