package com.crome.forecastpoint.util

import org.junit.Assert.assertEquals
import org.junit.Test

/** Times are whole minutes held as fractional hours; formatting must not lose a minute. */
class TimeFormatTest {
    @Test
    fun everyMinuteOfTheDayIsExact() {
        for (h in 0..23) for (m in 0..59) {
            val h12 = if (h % 12 == 0) 12 else h % 12
            val expected = "%d:%02d %s".format(h12, m, if (h < 12) "AM" else "PM")
            assertEquals(expected, CelestialCalculator.formatTime(h + m / 60.0))
        }
    }

    @Test
    fun roundingCarriesIntoTheNextHourAndDay() {
        assertEquals("11:00 AM", CelestialCalculator.formatTime(10.9999))
        assertEquals("12:00 AM", CelestialCalculator.formatTime(23.9999))
        assertEquals("—", CelestialCalculator.formatTime(Double.NaN))
    }

    @Test
    fun dayLengthIsExact() {
        // 10:57 AM to 2:51 PM
        assertEquals("3 hr 54 min", CelestialCalculator.formatDuration((14 + 51 / 60.0) - (10 + 57 / 60.0)))
        assertEquals("4 hr 00 min", CelestialCalculator.formatDuration(3.9999))
        assertEquals("—", CelestialCalculator.formatDuration(Double.NaN))
    }
}
