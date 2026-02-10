package com.nuwa.mesh.notifications

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.nuwa.mesh.MainActivity
import com.nuwa.mesh.R
import com.nuwa.mesh.data.mesh.MeshMessage

/**
 * ملف: NotificationManager.kt
 * الوظيفة: المحرك الذكي لإدارة التنبيهات المحلية بناءً على نوع الرسالة وأهميتها.
 */
class NuwaNotificationManager(private val context: Context) {

    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    companion object {
        const val CHANNEL_SOS = "nuwa_sos"
        const val CHANNEL_CHAT = "nuwa_chat"
        const val CHANNEL_SYSTEM = "nuwa_system"
    }

    init {
        createChannels()
    }

    private fun createChannels() {
        val sosChannel = NotificationChannel(CHANNEL_SOS, "SOS Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Critical emergency alerts"
            enableVibration(true)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val chatChannel = NotificationChannel(CHANNEL_CHAT, "Messages", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Directed messages from other nodes"
        }

        val systemChannel = NotificationChannel(CHANNEL_SYSTEM, "System", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Network activity status"
        }

        manager.createNotificationChannels(listOf(sosChannel, chatChannel, systemChannel))
    }

    fun notifyMessage(message: MeshMessage) {
        val channelId = if (message.isSos()) CHANNEL_SOS else CHANNEL_CHAT
        val title = if (message.isSos()) "!!! SOS EMERGENCY !!!" else "New Message"
        
        val intent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.nuwa_logo)
            .setContentTitle(title)
            .setContentText(message.payload)
            .setPriority(if (message.isSos()) NotificationCompat.PRIORITY_MAX else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        manager.notify(message.messageId.hashCode(), notification)
    }
}
