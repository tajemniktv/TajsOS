package com.tajemniktv.tajos.ui.screens.briefing

import kotlinx.datetime.TimeZone
import kotlin.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals

class BriefingScreenTest {
    @Test fun everyHourUsesTheExpectedGreetingPeriod() {
        val expected = listOf("night", "night", "night", "night", "night",
            "morning", "morning", "morning", "morning", "morning", "morning", "morning",
            "afternoon", "afternoon", "afternoon", "afternoon", "afternoon", "afternoon",
            "evening", "evening", "evening", "evening", "evening", "night")
        expected.forEachIndexed { hour, period -> assertEquals(period, briefingPeriodForHour(hour), "hour=$hour") }
    }

    @Test fun elapsedHoursRoundDownAndFutureUpdatesClampToZero() {
        val now = 200_000_000L
        for ((elapsed, expected) in listOf(0L to 0L, -3_600_001L to 0L, 60_000L to 0L,
            3_599_999L to 0L, 3_600_000L to 1L, 82_800_000L to 23L,
            86_400_000L to 24L, 172_800_000L to 48L)) {
            assertEquals(expected, relativeHourDiff(now, now - elapsed), "elapsed=$elapsed")
        }
    }

    @Test fun clockFormattingUsesTheTimestampAndExplicitTimezoneAcrossDst() {
        for ((instant, zone, expected) in listOf(
            Triple("1970-01-01T00:00:00Z", "UTC", "00:00"),
            Triple("2026-10-31T12:34:56Z", "UTC", "12:34"),
            Triple("2026-10-31T12:34:56Z", "Europe/Warsaw", "13:34"),
            Triple("2026-03-29T00:30:00Z", "Europe/Warsaw", "01:30"),
            Triple("2026-03-29T01:30:00Z", "Europe/Warsaw", "03:30"),
            Triple("2026-10-25T00:30:00Z", "Europe/Warsaw", "02:30"),
            Triple("2026-10-25T01:30:00Z", "Europe/Warsaw", "02:30"),
        )) assertEquals(expected, formatClockTime(Instant.parse(instant).toEpochMilliseconds(), TimeZone.of(zone)), "$instant $zone")
    }
}
