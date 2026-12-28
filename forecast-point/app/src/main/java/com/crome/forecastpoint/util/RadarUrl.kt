package com.crome.forecastpoint.util

import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64
import java.util.Locale

/**
 * Builds a [radar.weather.gov](https://radar.weather.gov) bookmark URL that opens the
 * "Weather for a location" view centered on the given coordinates.
 *
 * RIDGE2 stores map state as `?settings=v1_<base64(json)>` where center/location are
 * GeoJSON-style `[longitude, latitude]`.
 *
 * The hazards layer (colored watch and warning areas) starts hidden so the radar is easy to see.
 * It can be turned back on there with the Hazards slider in the layer options.
 */
object RadarUrl {
    private const val BASE = "https://radar.weather.gov/"

    fun forCoordinates(latitude: Double, longitude: Double, zoom: Int = 8): String {
        val lon = roundCoord(longitude)
        val lat = roundCoord(latitude)
        val center = JSONArray().put(lon).put(lat)

        val agenda = JSONObject()
            .put("id", "weather")
            .put("center", center)
            .put("location", JSONArray().put(lon).put(lat))
            .put("zoom", zoom)

        return withSettings(agenda)
    }

    /** National view, for when no city is selected. */
    fun generic(): String = withSettings(
        JSONObject()
            .put("id", "national")
            .put("center", JSONArray().put(-95).put(37))
            .put("location", JSONObject.NULL)
            .put("zoom", 4),
    )

    private fun withSettings(agenda: JSONObject): String {
        val settings = JSONObject()
            .put("agenda", agenda.put("layer", "bref_qcd"))
            .put("animating", false)
            .put("base", "standard")
            .put("artcc", false)
            .put("county", false)
            .put("cwa", false)
            .put("rfc", false)
            .put("state", false)
            .put("menu", true)
            .put("shortFusedOnly", false)
            .put("opacity", JSONObject().put("alerts", 0))
        val encoded = Base64.getEncoder().encodeToString(settings.toString().toByteArray(Charsets.UTF_8))
        return BASE + "?settings=v1_" + encoded
    }

    private fun roundCoord(value: Double): Double =
        String.format(Locale.US, "%.4f", value).toDouble()
}
