package com.crome.forecastpoint.data

import org.junit.Assert.assertEquals
import org.junit.Test

class SpaceWeatherPeriodsTest {
    private val now = 1_800_000_000L

    private fun period(hours: Int, g: String, status: String) =
        SpaceWeatherService.Period(now + hours * 3600L, "", 1.0, g, status)

    private fun snapshot(vararg periods: SpaceWeatherService.Period) = SpaceWeatherService.Snapshot(
        updatedAtEpochMs = now * 1000L,
        currentGScale = "G0",
        currentGText = "none",
        periods = periods.toList(),
    )

    @Test
    fun `recent stops at now and upcoming starts after it`() {
        val s = snapshot(period(-3, "G0", "Observed"), period(-1, "G0", "Estimated"), period(2, "G0", "Estimated"), period(26, "G0", "Predicted"))
        assertEquals(listOf(-3L, -1L), s.recent(now * 1000L).map { (it.epochSec - now) / 3600L })
        assertEquals(listOf(2L, 26L), s.upcoming(now * 1000L).map { (it.epochSec - now) / 3600L })
    }

    @Test
    fun `a storm estimated for the next hours raises the alert level`() {
        val s = snapshot(period(2, "G2", "Estimated"))
        assertEquals(SpaceWeatherService.SpaceWeatherAlert.Active, s.alertLevel(nowEpochMs = now * 1000L))
    }

    @Test
    fun `a storm that has passed does not`() {
        val s = snapshot(period(-20, "G2", "Observed"), period(2, "G0", "Estimated"))
        assertEquals(SpaceWeatherService.SpaceWeatherAlert.Quiet, s.alertLevel(nowEpochMs = now * 1000L))
    }
}
