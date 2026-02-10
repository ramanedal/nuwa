/**
 * ملف: MeshForegroundService.kt
 * الوظيفة: المحرك الدائم لـ NUWA ونظام الوعي اللحظي في الخلفية.
 */
package com.nuwa.mesh.core

import android.app.*
import android.bluetooth.BluetoothAdapter
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.nuwa.mesh.R
import com.nuwa.mesh.MainActivity
import com.nuwa.mesh.core.network.BleScanner
import com.nuwa.mesh.core.network.MeshRepository
import com.nuwa.mesh.core.network.models.MeshMessage
import com.nuwa.mesh.data.ble.BleAdvertiser
import com.nuwa.mesh.data.mesh.MeshManager
import com.nuwa.mesh.data.mesh.MeshRouter
import com.nuwa.mesh.data.mesh.NeighborsManager
import com.nuwa.mesh.data.mesh.MeshSender
import com.nuwa.mesh.data.mesh.NodeStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MeshForegroundService : Service() {

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.IO + job)

    private lateinit var meshManager: MeshManager
    private val myNodeId = "node_${android.os.Build.SERIAL.take(6)}" // Example ID

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        initializeMeshManager()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val notification = createNotification(
            channelId = CHANNEL_PRESENCE,
            title = "NUWA Mesh is Active",
            content = "You are connected to the offline network."
        )
        startForeground(NOTIFICATION_ID, notification)

        // بدء تشغيل الشبكة
        meshManager.startNetwork(myNodeId)

        listenForMessages()
        
        return START_STICKY
    }

    private fun initializeMeshManager() {
        val bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        val advertiser = BleAdvertiser(bluetoothAdapter)
        
        val router = MeshRouter(
            myNodeId = myNodeId,
            advertiser = advertiser,
            scope = scope,
            getCurrentStatus = { NodeStatus(batteryLevel = 100, isCharging = false) },
            onMessage = { _ ->
                // Handle incoming packets if needed
            }
        )

        // NeighborsManager and MeshSender are objects, so we pass them directly
        meshManager = MeshManager.getInstance(
            scanner = BleScanner(applicationContext),
            neighborsManager = NeighborsManager,
            router = router,
            sender = MeshSender
        )
    }

    private fun listenForMessages() {
        // الاستماع للرسائل القادمة من الـ Repository
        MeshRepository.messages.onEach { messages ->
            messages.lastOrNull()?.let { newMessage ->
                if (newMessage.isUserMessage()) {
                    showChatNotification(newMessage)
                } else if (newMessage.isSos()) {
                    showSosNotification(newMessage)
                }
            }
        }.launchIn(scope)
    }

    private fun showChatNotification(message: MeshMessage) {
        val notification = createNotification(
            channelId = CHANNEL_CHAT,
            title = "New Message from ${message.senderNodeId.take(8)}",
            content = message.payload
        )
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(CHAT_NOTIFICATION_ID, notification)
    }

    private fun showSosNotification(message: MeshMessage) {
        val notification = createNotification(
            channelId = CHANNEL_SOS,
            title = "!!! EMERGENCY SOS !!!",
            content = "SOS signal received from ${message.senderNodeId.take(8)}!"
        ).apply {
            flags = flags or Notification.FLAG_INSISTENT
        }
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(SOS_NOTIFICATION_ID, notification)
    }

    private fun createNotification(channelId: String, title: String, content: String): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE)

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle(title)
            .setContentText(content)
            .setSmallIcon(R.drawable.nuwa_logo)
            .setContentIntent(pendingIntent)
            .setOngoing(channelId == CHANNEL_PRESENCE)
            .build()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(NotificationManager::class.java)

        val presenceChannel = NotificationChannel(CHANNEL_PRESENCE, "Network Status", NotificationManager.IMPORTANCE_LOW)
        presenceChannel.description = "Persistent notification to keep the mesh network alive."

        val chatChannel = NotificationChannel(CHANNEL_CHAT, "Chat Messages", NotificationManager.IMPORTANCE_DEFAULT)
        chatChannel.description = "For incoming chat messages from other nodes."

        val sosChannel = NotificationChannel(CHANNEL_SOS, "SOS Alerts", NotificationManager.IMPORTANCE_HIGH)
        sosChannel.description = "For critical, high-priority emergency signals."

        manager.createNotificationChannels(listOf(presenceChannel, chatChannel, sosChannel))
    }

    override fun onDestroy() {
        job.cancel()
        meshManager.stopNetwork()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val CHANNEL_PRESENCE = "nuwa_presence_channel"
        const val CHANNEL_CHAT = "nuwa_chat_channel"
        const val CHANNEL_SOS = "nuwa_sos_channel"

        const val NOTIFICATION_ID = 101
        const val CHAT_NOTIFICATION_ID = 102
        const val SOS_NOTIFICATION_ID = 103
    }
}
