package com.adt.adtclient

import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.storage.SessionManager

/**
 * Test-only DeviceInfoProvider that returns predictable device headers.
 * Used in commonTest where platform-specific DeviceInfoProvider is not available.
 */
class TestDeviceInfoProvider : DeviceInfoProvider {
    override fun getHeaders(sessionManager: SessionManager): Map<String, String> = mapOf(
        "X-Device-Model" to "Test Device",
        "X-Device-OS" to "TestOS 1.0",
        "X-Device-ID" to sessionManager.getDeviceId(),
        "X-App-Version" to "1.0.0-test",
        "X-Platform" to "test",
        "X-Device-Brand" to "TestBrand",
        "X-Screen-Resolution" to "1080x1920",
        "X-Network-Type" to "wifi"
    )
}
