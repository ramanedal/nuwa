package com.nuwa.mesh.data.mesh

import android.content.Context
import com.nuwa.mesh.core.network.BleScanner
import com.nuwa.mesh.data.mesh.MeshRouter
import com.nuwa.mesh.data.mesh.MeshSender
import com.nuwa.mesh.data.mesh.NeighborsManager
import com.nuwa.mesh.data.mesh.MeshMessage
import com.nuwa.mesh.ui.screens.home.NetworkInitState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ملف: MeshManager.kt
 * الوظيفة: العقل المدبر والمتحكم الوحيد في دورة حياة الرسالة (Message Lifecycle).
 */
class MeshManager(
    private val scanner: BleScanner,
    private val neighborsManager: NeighborsManager,
    private val router: MeshRouter,
    private val sender: MeshSender
) {
    private val _networkState = MutableStateFlow<NetworkInitState>(NetworkInitState.Idle)
    val networkState: StateFlow<NetworkInitState> = _networkState.asStateFlow()

    val foundNodes = scanner.foundDevices

    fun startNetwork(nodeId: String) {
        _networkState.value = NetworkInitState.DiscoveringPeers
        scanner.startScan()
    }

    fun stopNetwork() {
        scanner.stopScan()
        _networkState.value = NetworkInitState.Idle
    }

    /**
     * إرسال رسالة وإدارة دورة حياتها
     */
    fun sendMessage(message: MeshMessage) {
        // 1. تم إنشاء الرسالة (بالفعل في الحالة CREATED)
        
        // 2. وضعها في طابور الإرسال
        message.state = MessageState.ENQUEUED
        // OutboxStore.save(message) // سيتم تفعيل التخزين لاحقاً
        
        // 3. محاولة الإرسال
        message.state = MessageState.SENDING
        try {
            router.send(
                payload = message.payload,
                scope = if (message.targetNodeId == null) MessageScope.BROADCAST else MessageScope.DIRECT,
                type = if (message.isSos()) PacketType.SOS else PacketType.CHAT,
                targetNodeId = message.targetNodeId
            )
        } catch (e: Exception) {
            message.state = MessageState.FAILED
        }
    }

    /**
     * معالجة الرسائل المستلمة وتحديث حالتها
     */
    fun onMessageReceived(message: MeshMessage, isForMe: Boolean) {
        if (isForMe) {
            message.state = MessageState.DELIVERED
        } else {
            message.state = MessageState.RELAYING
            // منطق التمرير (Routing)
        }
    }

    fun updateState(newState: NetworkInitState) {
        _networkState.value = newState
    }

    companion object {
        @Volatile
        private var INSTANCE: MeshManager? = null

        fun getInstance(context: Context): MeshManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildMeshManager(context).also { INSTANCE = it }
            }
        }

        private fun buildMeshManager(context: Context): MeshManager {
            val scanner = BleScanner(context)
            val neighborsManager = NeighborsManager()
            val sender = MeshSender(context)
            val router = MeshRouter(neighborsManager, sender)
            return MeshManager(scanner, neighborsManager, router, sender)
        }
    }
}
