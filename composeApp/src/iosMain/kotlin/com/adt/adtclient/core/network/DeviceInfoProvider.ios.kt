package com.adt.adtclient.core.network

import com.adt.adtclient.core.storage.SessionManager
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.useContents
import platform.UIKit.UIDevice
import platform.UIKit.UIScreen

class IosDeviceInfoProvider : DeviceInfoProvider {
    @OptIn(ExperimentalForeignApi::class)
    override fun getHeaders(sessionManager: SessionManager): Map<String, String> {
        val device = UIDevice.currentDevice
        val screen = UIScreen.mainScreen
        val scale = screen.scale
        val resolution = screen.bounds.useContents {
            "${(size.width * scale).toInt()}x${(size.height * scale).toInt()}"
        }
        return mapOf(
            "X-Device-Model" to device.model,
            "X-Device-OS" to "${device.systemName} ${device.systemVersion}",
            "X-Device-ID" to sessionManager.getDeviceId(),
            "X-App-Version" to getAppVersion(),
            "X-Platform" to "ios",
            "X-Device-Brand" to "Apple",
            "X-Screen-Resolution" to resolution,
            "X-Network-Type" to "unknown"
        )
    }

    private fun getAppVersion(): String {
        return platform.Foundation.NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String ?: "1.0"
    }
}
