package com.adt.adtclient.util

/**
 * Provide today's date as a string in format YYYY-MM-DD across platforms.
 */
expect fun todayDate(): String

/**
 * Timestamps para el flujo de reportes de incidentes (app-logica-movil-kmp.md):
 * `fechaCapturaUbicacion`, `expira` de las URLs de S3, etc. Implementado por
 * plataforma (java.time en Android, NSISO8601DateFormatter en iOS) en vez de
 * sumar kotlinx-datetime como dependencia nueva — el proyecto no la usa en
 * ningún otro lado y, en la combinación de versiones actual (Kotlin 2.3.20 +
 * kotlinx-datetime 0.6.2), `Clock.System` no resuelve en el target Native.
 */
expect fun nowIsoInstant(): String
expect fun nowEpochMillis(): Long

/** null si el string no es un instant ISO-8601 parseable. */
expect fun parseIsoInstantToEpochMillis(iso: String): Long?

/**
 * Convierte epoch millis (UTC) a (año, mes 1-12, día 1-31) usando el
 * algoritmo de Howard Hinnant (`civil_from_days`) — pura aritmética entera,
 * sin `java.time`/`kotlinx-datetime`, así que funciona igual en commonMain
 * sin necesitar expect/actual. Usado por el formulario de registro de
 * cliente para leer la fecha que devuelve el `DatePicker` de Material3
 * (que solo entrega epoch millis UTC del día seleccionado a medianoche).
 */
fun epochMillisToYmd(epochMillis: Long): Triple<Int, Int, Int> {
    val z = epochMillis.floorDiv(86_400_000L) + 719_468L
    val era = if (z >= 0) z else z - 146_096L
    val eraIndex = era.floorDiv(146_097L)
    val doe = era - eraIndex * 146_097L // [0, 146096]
    val yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365 // [0, 399]
    val y = yoe + eraIndex * 400
    val doy = doe - (365 * yoe + yoe / 4 - yoe / 100) // [0, 365]
    val mp = (5 * doy + 2) / 153 // [0, 11]
    val d = (doy - (153 * mp + 2) / 5 + 1).toInt() // [1, 31]
    val m = (if (mp < 10) mp + 3 else mp - 9).toInt() // [1, 12]
    val year = (if (m <= 2) y + 1 else y).toInt()
    return Triple(year, m, d)
}

/** "dd/MM/yyyy" — para mostrar en el formulario. */
fun formatDateDisplay(epochMillis: Long): String {
    val (y, m, d) = epochMillisToYmd(epochMillis)
    return "${d.toString().padStart(2, '0')}/${m.toString().padStart(2, '0')}/$y"
}

/** "yyyy-MM-dd" — formato de almacenamiento/API. */
fun formatDateApi(epochMillis: Long): String {
    val (y, m, d) = epochMillisToYmd(epochMillis)
    return "$y-${m.toString().padStart(2, '0')}-${d.toString().padStart(2, '0')}"
}

/** Edad en años cumplidos a partir de una fecha de nacimiento (epoch millis) y "ahora". */
fun ageInYears(birthEpochMillis: Long, nowEpochMillis: Long): Int {
    val (by, bm, bd) = epochMillisToYmd(birthEpochMillis)
    val (ny, nm, nd) = epochMillisToYmd(nowEpochMillis)
    var age = ny - by
    if (nm < bm || (nm == bm && nd < bd)) age--
    return age
}
