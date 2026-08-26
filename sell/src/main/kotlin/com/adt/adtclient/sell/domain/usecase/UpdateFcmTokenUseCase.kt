package com.adt.adtclient.sell.domain.usecase

import android.content.Context
import android.os.Build
import android.util.Log
import com.adt.adtclient.sell.data.remote.ApiService
import com.adt.adtclient.sell.data.remote.dto.DeviceInfoDto
import com.adt.adtclient.sell.data.remote.dto.UpdateFcmTokenRequestDto
import com.adt.adtclient.sell.utils.NotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class UpdateFcmTokenUseCase(
    private val apiService: ApiService
) {
    companion object {
        private const val TAG = "UpdateFcmTokenUseCase"
    }

    /**
     * Envía el token FCM al servidor backend con información del dispositivo
     */
    suspend fun execute(context: Context): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            // Obtener el token FCM
            val fcmToken = NotificationHelper.getFcmToken()

            if (fcmToken == null) {
                Log.e(TAG, "No se pudo obtener el token FCM")
                return@withContext Result.failure(Exception("Token FCM no disponible"))
            }

            // Obtener o generar device_id
            val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
            val deviceId = prefs.getString("device_id", null) ?: run {
                val newDeviceId = UUID.randomUUID().toString()
                prefs.edit().putString("device_id", newDeviceId).apply()
                newDeviceId
            }

            // Obtener información del dispositivo
            val deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
            val deviceOS = "Android ${Build.VERSION.RELEASE}"
            val appVersion = try {
                context.packageManager.getPackageInfo(context.packageName, 0).versionName ?: "1.0.0"
            } catch (_: Exception) {
                "1.0.0"
            }

            Log.d(TAG, "Enviando token FCM al servidor")
            Log.d(TAG, "Device: $deviceName, OS: $deviceOS, Version: $appVersion")

            // Construir el request con la nueva estructura
            val deviceInfo = DeviceInfoDto(
                deviceId = deviceId,
                deviceName = deviceName,
                deviceOs = deviceOS,
                appVersion = appVersion
            )

            val request = UpdateFcmTokenRequestDto(
                fcmToken = fcmToken,
                platform = "android",
                deviceInfo = deviceInfo
            )

            // Enviar al servidor
            val response = apiService.updateFcmToken(request)

            if (response.success) {
                Log.d(TAG, "Token FCM registrado exitosamente. Device ID: ${response.deviceId}")
                Result.success(true)
            } else {
                Log.e(TAG, "Error al registrar token FCM: ${response.error}")
                Result.failure(Exception(response.error ?: response.message ?: "Error desconocido"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error enviando token FCM al servidor", e)
            Result.failure(e)
        }
    }
}
