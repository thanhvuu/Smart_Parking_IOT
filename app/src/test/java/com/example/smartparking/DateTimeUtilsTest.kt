package com.example.smartparking

import com.example.smartparking.core.util.DateTimeUtils
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class DateTimeUtilsTest {

    @Test
    fun formatDateTime_handlesMillisAndSecondsConsistently() {
        val zone = ZoneId.of("Asia/Ho_Chi_Minh")
        val target = ZonedDateTime.of(2026, 10, 20, 8, 15, 0, 0, zone)
        val millis = target.toInstant().toEpochMilli()
        val seconds = target.toEpochSecond()

        assertEquals("08:15 — 20/10/2026", DateTimeUtils.formatDateTime(millis, zone))
        assertEquals("08:15 — 20/10/2026", DateTimeUtils.formatDateTime(seconds, zone))
        assertEquals("08:15", DateTimeUtils.formatTimeOnly(millis, zone))
    }

    @Test
    fun formatDateTime_returnsFallbackWhenNullOrNonPositive() {
        assertEquals("Chưa cập nhật", DateTimeUtils.formatDateTime(null))
        assertEquals("Chưa cập nhật", DateTimeUtils.formatDateTime(0L))
        assertEquals("--:--", DateTimeUtils.formatTimeOnly(null))
    }
}
