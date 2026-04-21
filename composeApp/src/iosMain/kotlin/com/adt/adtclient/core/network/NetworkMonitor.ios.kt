package com.adt.adtclient.core.network

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

actual class NetworkMonitor {
    // iOS: For a production app, use NWPathMonitor from Network framework.
    // For now, assume connected and update when we detect failures.
    private val _isConnected = MutableStateFlow(true)
    actual val isConnected: StateFlow<Boolean> = _isConnected
}
