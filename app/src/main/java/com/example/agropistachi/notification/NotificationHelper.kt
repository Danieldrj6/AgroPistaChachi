package com.example.agropistachi.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.agropistachi.MainActivity
import com.example.agropistachi.R

class NotificationHelper(private val context: Context) {

    companion object {
        const val CHANNEL_CRITICAL_ID = "agroalerta_critical_channel"
        const val CHANNEL_CRITICAL_NAME = "AgroAlerta - Alertas Críticas"
    }

    init {
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val criticalChannel = NotificationChannel(
                CHANNEL_CRITICAL_ID,
                CHANNEL_CRITICAL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal exclusivo para alertas críticas urgentes: heladas, fugas de agua y estanque crítico."
                enableVibration(true)
            }
            notificationManager.createNotificationChannel(criticalChannel)
        }
    }

    /**
     * Muestra exclusivamente notificaciones de alertas críticas del sistema.
     */
    fun showCriticalNotification(title: String, message: String, notificationId: Int = System.currentTimeMillis().toInt()) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_CRITICAL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, builder.build())
    }
}
