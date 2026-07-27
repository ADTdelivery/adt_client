package com.adt.adtclient.core.platform

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.adt.adtclient.MainActivity
import com.adt.adtclient.core.network.DeviceInfoProvider
import com.adt.adtclient.core.storage.SessionManager
import com.adt.adtclient.domain.repository.AuthRepository
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class MyFirebaseMessagingService : FirebaseMessagingService(), KoinComponent {

    private val authRepository: AuthRepository by inject()
    private val sessionManager: SessionManager by inject()
    private val deviceInfoProvider: DeviceInfoProvider by inject()
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        private const val TAG = "MyFirebaseMsgSvc"
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // onNewToken is triggered on first generation/rotation, not every app launch.
        android.util.Log.d(TAG, "FCM token updated: $token")
        registerFcmTokenIfSessionExists(token)
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)

        val title = message.notification?.title ?: message.data["title"] ?: "Notificación"
        val body = message.notification?.body ?: message.data["body"] ?: ""
        val deepLink = message.data["deep_link"]
        val tipo = message.data["tipo"]

        android.util.Log.d(
            TAG,
            "[MantPreventivo] onMessageReceived: tipo=$tipo title=\"$title\" deepLink=$deepLink data=${message.data}"
        )

        sendNotification(title, body, deepLink)
    }

    override fun onDestroy() {
        ioScope.cancel()
        super.onDestroy()
    }

    private fun registerFcmTokenIfSessionExists(fcmToken: String) {
        if (!sessionManager.hasToken()) {
            android.util.Log.d(TAG, "Skipping FCM registration: no active session/token")
            return
        }

        val headers = deviceInfoProvider.getHeaders(sessionManager)
        ioScope.launch {
            authRepository.registerFcm(
                fcmToken = fcmToken,
                platform = headers["X-Platform"] ?: "android",
                deviceId = sessionManager.getDeviceId(),
                deviceName = headers["X-Device-Model"] ?: "unknown",
                deviceOs = headers["X-Device-OS"] ?: "unknown",
                appVersion = headers["X-App-Version"] ?: "1.0.0"
            ).onFailure { error ->
                android.util.Log.e(TAG, "FCM registration failed", error)
            }
        }
    }

    private fun sendNotification(title: String, body: String, deepLink: String? = null) {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            if (!deepLink.isNullOrBlank()) {
                putExtra(MainActivity.EXTRA_DEEP_LINK, deepLink)
                android.util.Log.d(TAG, "[MantPreventivo] sendNotification: attaching deepLink extra=$deepLink")
            } else {
                android.util.Log.d(TAG, "[MantPreventivo] sendNotification: no deep_link in payload, plain notification")
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )

        val channelId = "default_channel"
        val notificationBuilder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Replace with app icon later
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_HIGH)

        val notificationManager = getSystemService(NotificationManager::class.java) ?: return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notificaciones Generales",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notificationId = System.currentTimeMillis().toInt()
        notificationManager.notify(notificationId, notificationBuilder.build())
        android.util.Log.d(TAG, "[MantPreventivo] sendNotification: posted to tray, id=$notificationId")
    }
}
