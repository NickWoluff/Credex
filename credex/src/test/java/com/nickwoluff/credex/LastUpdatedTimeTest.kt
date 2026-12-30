package com.nickwoluff.credex

import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class LastUpdatedTimeTest {
    private val zone = ZoneId.of("Asia/Shanghai")
    private val now = ZonedDateTime.of(2026, 12, 30, 10, 15, 0, 0, zone).toInstant().toEpochMilli()

    @Test
    fun sameDayShowsOnlyTime() {
        val updated = ZonedDateTime.of(2026, 12, 30, 8, 5, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals("08:05", LastUpdatedTime.format(LastUpdatedTime.timestamp(updated), now, zone))
    }

    @Test
    fun previousDayInSameYearIncludesMonthAndDay() {
        val updated = ZonedDateTime.of(2026, 12, 29, 23, 30, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals("12-29 23:30", LastUpdatedTime.format(LastUpdatedTime.timestamp(updated), now, zone))
    }

    @Test
    fun previousYearIncludesYearMonthAndDay() {
        val updated = ZonedDateTime.of(2025, 12, 31, 23, 30, 0, 0, zone).toInstant().toEpochMilli()

        assertEquals("2025-12-31 23:30", LastUpdatedTime.format(LastUpdatedTime.timestamp(updated), now, zone))
    }

    @Test
    fun legacyTimeWithoutDateIsNotMistakenForToday() {
        assertEquals("未知日期 21:57", LastUpdatedTime.format("21:57", now, zone))
        assertEquals("--", LastUpdatedTime.format("--", now, zone))
    }
}
