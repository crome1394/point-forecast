package com.crome.forecastpoint.data

import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class JsonTextTest {
    private val alert = JSONObject("""{"instruction": null, "headline": " ", "event": "Flood Warning"}""")

    @Test
    fun `json null, blank and missing are all null`() {
        assertNull(alert.textOrNull("instruction"))
        assertNull(alert.textOrNull("headline"))
        assertNull(alert.textOrNull("ends"))
    }

    @Test
    fun `real text is kept`() {
        assertEquals("Flood Warning", alert.textOrNull("event"))
    }
}
