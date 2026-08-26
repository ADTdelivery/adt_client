package com.adt.adtclient.sell.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

object NotificationHelper {

    private const val TAG = "NotificationHelper"

    /**
     * Verifica si los permisos de notificación están otorgados (Android 13+)
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            // En versiones anteriores a Android 13, el permiso está otorgado por defecto
            true
        }
    }

    /**
     * Obtiene el token FCM actual de forma asíncrona
     */
    suspend fun getFcmToken(): String? {
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            Log.d(TAG, "Token FCM obtenido: $token")

            // Guardar el token en SharedPreferences
            token
        } catch (e: Exception) {
            Log.e(TAG, "Error obteniendo token FCM", e)
            null
        }
    }

    /**
     * Suscribe al usuario a un tópico
     */
    suspend fun subscribeToTopic(topic: String): Boolean {
        return try {
            FirebaseMessaging.getInstance().subscribeToTopic(topic).await()
            Log.d(TAG, "Suscrito al tópico: $topic")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error suscribiéndose al tópico: $topic", e)
            false
        }
    }

    /**
     * Desuscribe al usuario de un tópico
     */
    suspend fun unsubscribeFromTopic(topic: String): Boolean {
        return try {
            FirebaseMessaging.getInstance().unsubscribeFromTopic(topic).await()
            Log.d(TAG, "Desuscrito del tópico: $topic")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error desuscribiéndose del tópico: $topic", e)
            false
        }
    }

    /**
     * Guarda el token FCM en SharedPreferences
     */
    fun saveFcmToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()
        Log.d(TAG, "Token FCM guardado en SharedPreferences")
    }

    /**
     * Obtiene el token FCM guardado en SharedPreferences
     */
    fun getSavedFcmToken(context: Context): String? {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        return prefs.getString("fcm_token", null)
    }

    /**
     * Limpia el token FCM guardado (útil al cerrar sesión)
     */
    fun clearFcmToken(context: Context) {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        prefs.edit().remove("fcm_token").apply()
        Log.d(TAG, "Token FCM eliminado de SharedPreferences")
    }

    /**
     * Limpia todos los datos de sesión guardados en SharedPreferences (útil al cerrar sesión)
     * Esto incluye: FCM token, preferencias de navegación, etc.
     */
    fun clearAllSessionData(context: Context) {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().apply()
        Log.d(TAG, "Todos los datos de sesión eliminados de SharedPreferences")
    }
}
