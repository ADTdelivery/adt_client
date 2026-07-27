package com.adt.adtclient.core.platform

/**
 * Lightweight cross-platform logger for tracing the Mantenimiento Preventivo flow
 * end-to-end (notification tap → deep link → full screen → API calls), since
 * android.util.Log isn't available in commonMain. Filter logcat by "MantPreventivo".
 */
object MaintLog {
    fun d(component: String, message: String) {
        println("[MantPreventivo][$component] $message")
    }

    fun e(component: String, message: String, throwable: Throwable? = null) {
        println("[MantPreventivo][$component] ERROR: $message${throwable?.let { " — ${it.message}" } ?: ""}")
    }
}
