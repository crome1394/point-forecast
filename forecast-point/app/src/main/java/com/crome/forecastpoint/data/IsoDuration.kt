package com.crome.forecastpoint.data

/** Length of an NWS grid interval, such as `PT6H` or `P1DT12H`. */
internal object IsoDuration {
    private val pattern = Regex("""P(?:(\d+)D)?(?:T(?:(\d+)H)?(?:(\d+)M)?)?""")

    /** Whole hours, with minutes rounded up; at least 1, also when [duration] can't be read. */
    fun hours(duration: String): Int {
        val (days, hours, minutes) = pattern.matchEntire(duration)?.destructured ?: return 1
        val total = (days.toIntOrNull() ?: 0) * 24 + (hours.toIntOrNull() ?: 0) +
            if ((minutes.toIntOrNull() ?: 0) > 0) 1 else 0
        return total.coerceAtLeast(1)
    }
}
