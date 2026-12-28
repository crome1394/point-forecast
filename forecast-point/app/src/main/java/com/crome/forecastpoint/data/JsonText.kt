package com.crome.forecastpoint.data

import org.json.JSONObject

/** The text at [key], or null when it is missing, blank or JSON null ([JSONObject.optString] gives "null" for that). */
internal fun JSONObject.textOrNull(key: String): String? =
    if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() }
