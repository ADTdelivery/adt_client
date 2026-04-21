package com.adt.adtclient.core.network

import kotlinx.coroutines.flow.StateFlow

/**
 * Monitors network connectivity in real-time.
 * Emits true/false when network state changes.
 * Used by the "Sin conexión" dialog shown automatically.
 */
expect class NetworkMonitor {
    val isConnected: StateFlow<Boolean>
}
