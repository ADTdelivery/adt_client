package com.adt.adtclient.core.network

import com.adt.adtclient.core.storage.SessionManager

/**
 * Provides device-specific headers for all HTTP requests.
 * Platform-specific implementations provide OS, model, brand, resolution, and network info.
 */
interface DeviceInfoProvider {
    fun getHeaders(sessionManager: SessionManager): Map<String, String>
}
