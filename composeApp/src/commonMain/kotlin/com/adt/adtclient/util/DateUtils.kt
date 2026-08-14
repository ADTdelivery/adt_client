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
