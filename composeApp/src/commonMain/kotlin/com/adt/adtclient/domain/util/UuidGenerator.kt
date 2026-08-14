package com.adt.adtclient.domain.util

/**
 * Generador de UUID v4-ish sin dependencias de plataforma. Usado para
 * `claveIdempotencia` (secc. 3, paso 1) y para los `localId` de la cola
 * offline (secc. 4) del flujo de reportes de incidentes — necesita ser
 * puramente Kotlin porque se genera en commonMain sin acceso a
 * java.util.UUID ni NSUUID.
 */
object UuidGenerator {
    private val chars = "0123456789abcdef"

    fun generate(): String {
        val sections = listOf(8, 4, 4, 4, 12)
        return sections.joinToString("-") { length ->
            (1..length).map { chars.random() }.joinToString("")
        }
    }
}
