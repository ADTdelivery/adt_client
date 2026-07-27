package com.adt.adtclient.core.platform

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Bridges a deep link carried by a system push notification tap (read from the
 * platform Intent, e.g. in androidMain) into commonMain, where App() consumes it
 * once the nav graph is past the splash screen.
 */
object PendingDeepLink {
    private val _flow = MutableStateFlow<String?>(null)
    val flow: StateFlow<String?> = _flow

    fun set(link: String) {
        MaintLog.d("PendingDeepLink", "set: $link")
        _flow.value = link
    }

    fun clear() {
        MaintLog.d("PendingDeepLink", "clear")
        _flow.value = null
    }
}
