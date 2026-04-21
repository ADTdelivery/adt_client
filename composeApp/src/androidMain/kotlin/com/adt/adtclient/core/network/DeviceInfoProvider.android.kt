package com.adt.adtclient.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import com.adt.adtclient.core.storage.SessionManager

class AndroidDeviceInfoProvider(
    private val context: Context
) : DeviceInfoProvider {
    override fun getHeaders(sessionManager: SessionManager): Map<String, String> = mapOf(
        "X-Device-Model" to "${Build.MANUFACTURER} ${Build.MODEL}",
        "X-Device-OS" to "Android ${Build.VERSION.RELEASE}",
        "X-Device-ID" to sessionManager.getDeviceId(),
        "X-App-Version" to getAppVersion(),
        "X-Platform" to "android",
        "X-Device-Brand" to Build.BRAND,
        "X-Screen-Resolution" to getResolution(),
        "X-Network-Type" to getNetworkType()
    )

    private fun getAppVersion(): String {
        return try {
            val pInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            pInfo.versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    private fun getResolution(): String {
        val dm = context.resources.displayMetrics
        return "${dm.widthPixels}x${dm.heightPixels}"
    }

    private fun getNetworkType(): String {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return "unknown"
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "wifi"
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "cellular"
            else -> "other"
        }
    }
}
