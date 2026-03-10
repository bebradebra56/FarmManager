package com.farmenegse.mensefa.lkjh.presentation.notificiation

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.os.bundleOf
import com.farmenegse.mensefa.FarmManagerActivity
import com.farmenegse.mensefa.R
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

private const val FARM_MANAGER_CHANNEL_ID = "farm_manager_notifications"
private const val FARM_MANAGER_CHANNEL_NAME = "FarmManager Notifications"
private const val FARM_MANAGER_NOT_TAG = "FarmManager"

class FarmManagerPushService : FirebaseMessagingService(){
    override fun onNewToken(token: String) {
        super.onNewToken(token)
    }

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        // Обработка notification payload
        remoteMessage.notification?.let {
            if (remoteMessage.data.contains("url")) {
                farmManagerShowNotification(it.title ?: FARM_MANAGER_NOT_TAG, it.body ?: "", data = remoteMessage.data["url"])
            } else {
                farmManagerShowNotification(it.title ?: FARM_MANAGER_NOT_TAG, it.body ?: "", data = null)
            }
        }

    }

    private fun farmManagerShowNotification(title: String, message: String, data: String?) {
        val farmManagerNotificationManager =
            getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        // Создаем канал уведомлений для Android 8+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                FARM_MANAGER_CHANNEL_ID,
                FARM_MANAGER_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            )
            farmManagerNotificationManager.createNotificationChannel(channel)
        }

        val farmManagerIntent = Intent(this, FarmManagerActivity::class.java).apply {
            putExtras(bundleOf(
                "url" to data
            ))
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        val farmManagerPendingIntent = PendingIntent.getActivity(
            this,
            0,
            farmManagerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val farmManagerNotification = NotificationCompat.Builder(this, FARM_MANAGER_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.farm_manager_noti_ic)
            .setAutoCancel(true)
            .setContentIntent(farmManagerPendingIntent)
            .build()

        farmManagerNotificationManager.notify(System.currentTimeMillis().toInt(), farmManagerNotification)
    }

}