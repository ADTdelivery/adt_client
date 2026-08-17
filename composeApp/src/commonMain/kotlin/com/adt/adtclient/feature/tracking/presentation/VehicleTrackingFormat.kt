package com.adt.adtclient.feature.tracking.presentation

/**
 * Helpers de formateo puros (sin estado, sin plataforma) para la pantalla de
 * rastreo GPS. Usan epoch millis (`nowEpochMillis`/`parseIsoInstantToEpochMillis`
 * de `util/DateUtils.kt`) en vez de `kotlinx.datetime.Clock`/`Instant`
 * directo — ese proyecto ya documentó que `Clock.System` no resuelve en el
 * target Native con la combinación Kotlin 2.3.20 + kotlinx-datetime 0.6.2,
 * de ahí el expect/actual existente; se reutiliza en vez de reintroducir el
 * mismo problema acá.
 */

/** N/NE/E/SE/S/SO/O/NO a partir del rumbo en grados (0°=norte, sentido horario). */
fun courseToCompass(course: Float): String {
    val directions = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
    val normalized = ((course % 360f) + 360f) % 360f
    val index = ((normalized + 22.5f) / 45f).toInt() % 8
    return directions[index]
}

/** "hace 12 s" / "hace 3 min" / "hace 2 h" / "hace 9 días" — para el header y "Actualizado hace...". */
fun formatElapsed(elapsedMs: Long): String {
    if (elapsedMs < 0) return "hace un momento"
    val seconds = elapsedMs / 1000
    return when {
        seconds < 60 -> "hace ${seconds}s"
        seconds < 3600 -> "hace ${seconds / 60} min"
        seconds < 86_400 -> "hace ${seconds / 3600} h"
        else -> "hace ${seconds / 86_400} días"
    }
}

/** "2 min" / "1 h 15 min" — para "tiempo detenido" (sin el prefijo "hace"). */
fun formatDuration(elapsedMs: Long): String {
    if (elapsedMs < 0) return "0s"
    val totalSeconds = elapsedMs / 1000
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return when {
        hours > 0 -> "${hours}h ${minutes}min"
        minutes > 0 -> "${minutes}min"
        else -> "${seconds}s"
    }
}

/** "850 m" / "12.3 km" — null si el dato no vino del dispositivo. */
fun formatDistanceMeters(meters: Double?): String? {
    if (meters == null) return null
    return if (meters >= 1000) "${roundTo1Decimal(meters / 1000)} km" else "${meters.toInt()} m"
}

/** `attributes.hours` de Traccar viene en MILISEGUNDOS acumulados de motor encendido. */
fun formatEngineHours(hoursMs: Double?): String? {
    if (hoursMs == null) return null
    val totalMinutes = (hoursMs / 60_000).toLong()
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return "${hours}h ${minutes}min"
}

/** "2026-08-15 14:32:10" a partir de un ISO-8601 crudo — sin conversión de zona horaria, solo legible. */
fun formatFixTimeDisplay(rawIso: String): String {
    if (rawIso.isBlank()) return "—"
    return rawIso.replace('T', ' ').take(19)
}

private fun roundTo1Decimal(value: Double): Double {
    val scaled = (value * 10).toInt()
    return scaled / 10.0
}
