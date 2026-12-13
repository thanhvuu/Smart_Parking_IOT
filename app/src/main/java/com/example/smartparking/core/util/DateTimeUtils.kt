package com.example.smartparking.core.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Formats epoch timestamps (seconds or milliseconds) into human-readable Vietnamese parking time strings.
 */
object DateTimeUtils {
    private const val SECONDS_THRESHOLD = 100_000_000_000L

    private val fullDateTimeFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm — dd/MM/yyyy", Locale.getDefault())

    private val timeOnlyFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

    fun formatDateTime(
        rawTimestamp: Long?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val millis = normalizeToMillis(rawTimestamp) ?: return "Chưa cập nhật"
        return Instant.ofEpochMilli(millis)
            .atZone(zoneId)
            .format(fullDateTimeFormatter)
    }

    fun formatTimeOnly(
        rawTimestamp: Long?,
        zoneId: ZoneId = ZoneId.systemDefault()
    ): String {
        val millis = normalizeToMillis(rawTimestamp) ?: return "--:--"
        return Instant.ofEpochMilli(millis)
            .atZone(zoneId)
            .format(timeOnlyFormatter)
    }

    fun normalizeToMillis(rawTimestamp: Long?): Long? {
        if (rawTimestamp == null || rawTimestamp <= 0L) return null
        return if (rawTimestamp < SECONDS_THRESHOLD) {
            rawTimestamp * 1_000L
        } else {
            rawTimestamp
        }
    }
}
