package com.crome.forecastpoint.data

import org.junit.Assert.assertEquals
import org.junit.Test

class IsoDurationTest {
    @Test
    fun `days count as 24 hours`() {
        assertEquals(132, IsoDuration.hours("P5DT12H"))
        assertEquals(38, IsoDuration.hours("P1DT14H"))
        assertEquals(24, IsoDuration.hours("P1D"))
    }

    @Test
    fun `hours and minutes`() {
        assertEquals(6, IsoDuration.hours("PT6H"))
        assertEquals(3, IsoDuration.hours("PT2H30M"))
        assertEquals(1, IsoDuration.hours("PT30M"))
    }

    @Test
    fun `unreadable is one hour`() {
        assertEquals(1, IsoDuration.hours(""))
        assertEquals(1, IsoDuration.hours("soon"))
    }
}
