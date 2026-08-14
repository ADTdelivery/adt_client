@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package com.adt.adtclient.util

import platform.Foundation.NSDate
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitYear
import platform.Foundation.NSCalendarUnitMonth
import platform.Foundation.NSCalendarUnitDay
import platform.Foundation.NSISO8601DateFormatter
import platform.Foundation.NSISO8601DateFormatWithInternetDateTime
import platform.Foundation.NSISO8601DateFormatWithFractionalSeconds
import platform.Foundation.timeIntervalSince1970

private val isoFormatter: NSISO8601DateFormatter by lazy {
    NSISO8601DateFormatter().apply {
        formatOptions = NSISO8601DateFormatWithInternetDateTime or NSISO8601DateFormatWithFractionalSeconds
    }
}

// Algunos backends devuelven instants sin fracción de segundo; el formatter
// estricto de arriba no los parsea, así que se intenta con este como respaldo.
private val isoFormatterNoFraction: NSISO8601DateFormatter by lazy {
    NSISO8601DateFormatter().apply {
        formatOptions = NSISO8601DateFormatWithInternetDateTime
    }
}

actual fun nowIsoInstant(): String = isoFormatter.stringFromDate(NSDate())

actual fun nowEpochMillis(): Long = (NSDate().timeIntervalSince1970 * 1000).toLong()

actual fun parseIsoInstantToEpochMillis(iso: String): Long? {
    val date = isoFormatter.dateFromString(iso) ?: isoFormatterNoFraction.dateFromString(iso)
    return date?.let { (it.timeIntervalSince1970 * 1000).toLong() }
}

actual fun todayDate(): String {
    val date = NSDate()
    val calendar = NSCalendar.currentCalendar
    val components = calendar.components(NSCalendarUnitYear or NSCalendarUnitMonth or NSCalendarUnitDay, date)
    val year = components.year
    val month = components.month
    val day = components.day
    val y = year.toString().padStart(4, '0')
    val m = month.toString().padStart(2, '0')
    val d = day.toString().padStart(2, '0')
    return "${'$'}y-${'$'}m-${'$'}d"
}
