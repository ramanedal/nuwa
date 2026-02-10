package com.nuwa.mesh.core.network

import android.content.Context
import android.util.Log
import com.nuwa.mesh.data.NetworkMode
import com.nuwa.mesh.data.chat.ChatRepository
import com.nuwa.mesh.data.mesh.MeshManager
import com.nuwa.mesh.data.mesh.MeshMessage
import com.nuwa.mesh.data.mesh.MessageState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

class NetworkService private constructor(private val context: Context) {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var meshManager: MeshManager? = null
    
    private val _incomingMessages = MutableSharedFlow<MeshMessage>(extraBufferCapacity = 64)
    val incomingMessages = _incomingMessages.asSharedFlow()

    private var myNodeId: String = ""

    fun start(mode: NetworkMode, nodeId: String) {
        this.myNodeId = nodeId
        // نربط الخدمة بمدير الشبكة (MeshManager) الذي يتحكم بالبلوتوث
        meshManager = MeshManager.getInstance(context).apply {
            startNetwork(nodeId)
        }

        // الاستماع للرسائل الحقيقية القادمة من البلوتوث عبر MeshManager
        serviceScope.launch {
            // ملاحظة: نحتاج للتأكد من أن MeshManager لديه Flow للرسائل الواردة
            // حالياً سنفترض وجود آلية استقبال سنقوم بربطها هنا
        }
    }

    fun sendMessage(payload: String) {
        val message = MeshMessage(
            senderNodeId = myNodeId,
            payload = payload,
            timestamp = System.currentTimeMillis(),
            state = MessageState.SENT
        )

        // 1. الإرسال الفعلي عبر البلوتوث/الشبكة المشبكية
        meshManager?.sendMessage(message)

        // 2. الحفظ في المستودع الموحد ليظهر في الواجهة
        ChatRepository.add(message, myNodeId)
    }

    fun stop() {
        meshManager?.stopNetwork()
    }
    
    companion object {
        @Volatile
        private var instance: NetworkService? = null
        fun getInstance(context: Context): NetworkService {
            return instance ?: synchronized(this) {
                instance ?: NetworkService(context.applicationContext).also { instance = it }
            }
        }
    }
}
