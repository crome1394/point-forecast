package com.crome.forecastpoint.data

import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** Issue #11: every forecast day showed today's sunrise and sunset. */
class DailySunTimesTest {
    private val fairbanksTz = TimeZone.getTimeZone("America/Anchorage")

    private fun period(name: String, iso: String?, isDay: Boolean) = ForecastPeriod(
        name = name,
        startTimeIso = iso,
        isDaytime = isDay,
        temperatureF = 0,
        tempLabel = if (isDay) "High" else "Low",
        popPct = null,
        weather = "Clear",
        detailedForecast = "Clear.",
        iconCode = "skc",
    )

    private fun days(vararg periods: ForecastPeriod) =
        NwsApi().buildDays(periods.toList(), 64.84, -147.72, fairbanksTz)

    private fun minutes(time: String?): Int {
        val (h, m, ampm) = Regex("""(\d+):(\d+) ([AP]M)""").matchEntire(time!!)!!.destructured
        return (h.toInt() % 12 + if (ampm == "PM") 12 else 0) * 60 + m.toInt()
    }

    @Test
    fun eachDayHasItsOwnSunTimes() {
        val result = days(
            period("Tonight", "2026-12-30T18:00:00-09:00", false),
            period("Thursday", "2026-12-31T06:00:00-09:00", true),
            period("Thursday Night", "2026-12-31T18:00:00-09:00", false),
            period("Wednesday", "2027-01-06T06:00:00-09:00", true),
        )
        assertEquals(3, result.size)
        // Days lengthen after the solstice: sunrise gets earlier and sunset later.
        result.zipWithNext { a, b ->
            assertTrue("${a.sunrise} -> ${b.sunrise}", minutes(b.sunrise) < minutes(a.sunrise))
            assertTrue("${a.sunset} -> ${b.sunset}", minutes(b.sunset) > minutes(a.sunset))
        }
    }

    @Test
    fun dateIsTakenInTheLocationTimeZone() {
        // The same instant, written in UTC (already the next date there).
        val local = days(period("Tonight", "2026-12-30T18:00:00-09:00", false)).single()
        val utc = days(period("Tonight", "2026-12-31T03:00:00+00:00", false)).single()
        assertNotNull(local.sunrise)
        assertEquals(local.sunrise, utc.sunrise)
        assertEquals(local.sunset, utc.sunset)
    }

    @Test
    fun unknownDateHasNoSunTimes() {
        val day = days(period("Thursday", null, true)).single()
        assertNull(day.sunrise)
        assertNull(day.sunset)
    }
}
