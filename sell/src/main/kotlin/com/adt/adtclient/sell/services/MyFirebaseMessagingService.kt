package com.adt.adtclient.sell.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import com.adt.adtclient.sell.MainActivity
import com.adt.adtclient.sell.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {

    companion object {
        private const val TAG = "FCMService"
        const val CHANNEL_ID = "adt_notifications"
        const val CHANNEL_NAME = "ADT Notificaciones"
        const val NOTIFICATION_ID = 1
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d(TAG, "Nuevo FCM Token: $token")

        // Guardar el token en SharedPreferences
        saveTokenToPreferences(token)

        // TODO: Enviar el token al servidor backend
        sendTokenToServer(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        Log.d(TAG, "Mensaje recibido de: ${message.from}")

        // Verificar si el mensaje contiene datos
        if (message.data.isNotEmpty()) {
            Log.d(TAG, "Datos del mensaje: ${message.data}")
            handleDataPayload(message.data)
        }

        // Verificar si el mensaje contiene notificación
        message.notification?.let { notification ->
            Log.d(TAG, "Título: ${notification.title}")
            Log.d(TAG, "Cuerpo: ${notification.body}")

            showNotification(
                title = notification.title ?: "ADT Corporation",
                message = notification.body ?: "",
                data = message.data
            )
        }
    }

    private fun handleDataPayload(data: Map<String, String>) {
        // Manejar diferentes tipos de notificaciones según los datos
        val type = data["type"]
        val title = data["title"] ?: "ADT Corporation"
        val message = data["message"] ?: "Nueva notificación"

        when (type) {
            // Estados de expedientes que van a "Active" (por_revisar o incompleto)
            "incompleto_expediente_documentacion" -> {
                // Expediente incompleto - documentación pendiente
                showNotification(title, message, data, navigateToActiveTab = true)
            }
            "incompleto_fase_final" -> {
                // Expediente incompleto - fase final pendiente
                showNotification(title, message, data, navigateToActiveTab = true)
            }

            // Estados de expedientes que van a "History" (completo, rechazado, aprobado)
            "completo" -> {
                // Expediente completo
                showNotification(title, message, data, navigateToActiveTab = false)
            }
            "rechazado" -> {
                // Expediente rechazado
                showNotification(title, message, data, navigateToActiveTab = false)
            }
            "aprobado_sin_desembolso" -> {
                // Expediente aprobado sin desembolso
                showNotification(title, message, data, navigateToActiveTab = false)
            }

            // Tipos genéricos (compatibilidad con notificaciones antiguas)
            "expediente_update" -> {
                // Actualización de expediente - por defecto a Active
                showNotification(title, message, data, navigateToActiveTab = true)
            }
            "expediente_approved" -> {
                // Expediente aprobado - va a History
                showNotification(title, message, data, navigateToActiveTab = false)
            }
            "expediente_rejected" -> {
                // Expediente rechazado - va a History
                showNotification(title, message, data, navigateToActiveTab = false)
            }
            "general" -> {
                // Notificación general - no navega a expedientes
                showNotification(title, message, data, navigateToActiveTab = null)
            }
            else -> {
                // Notificación por defecto - no navega a expedientes
                showNotification(title, message, data, navigateToActiveTab = null)
            }
        }
    }

    private fun showNotification(
        title: String,
        message: String,
        data: Map<String, String> = emptyMap(),
        navigateToActiveTab: Boolean? = null
    ) {
        createNotificationChannel()

        Log.d(TAG, "showNotification - title: $title, navigateToActiveTab: $navigateToActiveTab")

        // Crear intent para abrir la app al hacer clic en la notificación
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK

            // Agregar extras para navegación
            if (navigateToActiveTab != null) {
                putExtra("navigate_to", "loan_tracking")
                putExtra("show_active_tab", navigateToActiveTab)
                Log.d(TAG, "Intent extras agregados - navigate_to: loan_tracking, show_active_tab: $navigateToActiveTab")
            } else {
                Log.d(TAG, "navigateToActiveTab es null, no se agregan extras de navegación")
            }

            // Agregar datos extras del mensaje
            data.forEach { (key, value) ->
                putExtra(key, value)
                Log.d(TAG, "Extra del mensaje agregado - $key: $value")
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            System.currentTimeMillis().toInt(), // Usar timestamp para hacer cada notificación única
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        Log.d(TAG, "PendingIntent creado")

        // Construir la notificación
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Usar el icono de la app
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setColor(0xFF643DF2.toInt()) // Color morado de la app

        // Mostrar la notificación
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, notificationBuilder.build())
        Log.d(TAG, "Notificación mostrada")
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones de ADT Corporation"
                enableLights(true)
                lightColor = 0xFF643DF2.toInt()
                enableVibration(true)
            }

            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun saveTokenToPreferences(token: String) {
        val prefs = getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()
        Log.d(TAG, "Token guardado en SharedPreferences")
    }

    private fun sendTokenToServer(token: String) {
        // TODO: Implementar envío del token al backend
        // Esto se puede hacer con una llamada API usando Retrofit
        Log.d(TAG, "TODO: Enviar token al servidor: $token")

        // Ejemplo de lo que se podría hacer:
        // ServiceLocator.apiService.updateFcmToken(
        //     UpdateFcmTokenRequest(fcmToken = token)
        // )
    }

    /**
     * Función auxiliar para obtener el token actual desde cualquier parte de la app
     */
    fun getFcmToken(context: Context): String? {
        val prefs = context.getSharedPreferences("adt_prefs", Context.MODE_PRIVATE)
        return prefs.getString("fcm_token", null)
    }
}
