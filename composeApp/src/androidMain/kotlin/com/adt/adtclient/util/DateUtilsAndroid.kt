package com.adt.adtclient.util

import java.time.Instant
import java.time.LocalDate

actual fun todayDate(): String = LocalDate.now().toString()

actual fun nowIsoInstant(): String = Instant.now().toString()
actual fun nowEpochMillis(): Long = System.currentTimeMillis()

actual fun parseIsoInstantToEpochMillis(iso: String): Long? =
    runCatching { Instant.parse(iso).toEpochMilli() }.getOrNull()
