package com.crome.forecastpoint.util

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Base64

class RadarUrlTest {
    private fun settings(url: String): JSONObject {
        println("RADAR $url")
        return JSONObject(String(Base64.getDecoder().decode(url.substringAfter("?settings=v1_"))))
    }

    @Test
    fun `a city opens centered on it with hazards hidden`() {
        val s = settings(RadarUrl.forCoordinates(42.36012, -71.05891))
        assertEquals("[-71.0589,42.3601]", s.getJSONObject("agenda").getJSONArray("center").toString())
        assertEquals("weather", s.getJSONObject("agenda").getString("id"))
        assertEquals(0, s.getJSONObject("opacity").getInt("alerts"))
    }

    @Test
    fun `no city opens the national view with hazards hidden`() {
        val s = settings(RadarUrl.generic())
        assertEquals("national", s.getJSONObject("agenda").getString("id"))
        assertEquals(0, s.getJSONObject("opacity").getInt("alerts"))
    }
}
