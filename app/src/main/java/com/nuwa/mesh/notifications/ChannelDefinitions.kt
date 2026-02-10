package com.nuwa.mesh.notifications

import android.app.NotificationManager

/**
 * ملف: ChannelDefinitions.kt
 * الوظيفة: تعريف قنوات الإشعارات (Android Channels) حسب الأهمية.
 */
object ChannelDefinitions {
    const val SOS_CHANNEL_ID = "nuwa_sos_channel"
    const val CHAT_CHANNEL_ID = "nuwa_chat_channel"
    const val SYSTEM_CHANNEL_ID = "nuwa_system_channel"

    data class ChannelConfig(
        val id: String,
        val name: String,
        val description: String,
        val importance: Int
    )

    val channels = listOf(
        ChannelConfig(
            SOS_CHANNEL_ID,
            "NUWA SOS Alerts",
            "Critical emergency signals from nearby nodes",
            NotificationManager.IMPORTANCE_HIGH
        ),
        ChannelConfig(
            CHAT_CHANNEL_ID,
            "NUWA Messages",
            "Directed messages from your contacts",
            NotificationManager.IMPORTANCE_DEFAULT
        ),
        ChannelConfig(
            SYSTEM_CHANNEL_ID,
            "NUWA System",
            "Network status and background activity",
            NotificationManager.IMPORTANCE_LOW
        )
    )
}
