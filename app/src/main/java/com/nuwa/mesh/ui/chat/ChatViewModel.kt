package com.nuwa.mesh.ui.chat

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuwa.mesh.core.network.NetworkService
import com.nuwa.mesh.data.chat.ChatMessage
import com.nuwa.mesh.data.chat.ChatRepository
import com.nuwa.mesh.data.mesh.MeshMessage
import com.nuwa.mesh.data.mesh.MessageState
import kotlinx.coroutines.launch
import java.util.UUID

class ChatViewModel(
    private val repo: ChatRepository,
    private val myNodeId: String
) : ViewModel() {

    private val _messages = mutableStateListOf<ChatMessage>()
    val messages: List<ChatMessage> = _messages

    init {
        refreshMessages()
        observeNetwork()
    }

    /**
     * مراقبة الرسائل الواردة من الشبكة وتحديث القائمة فوراً
     */
    private fun observeNetwork() {
        viewModelScope.launch {
            NetworkService.getInstance().incomingMessages.collect { networkMsg ->
                // تحويل رسالة الشبكة إلى رسالة متوافقة مع المستودع
                val meshMsg = MeshMessage(
                    messageId = networkMsg.id,
                    senderNodeId = networkMsg.senderNodeId,
                    payload = networkMsg.payload,
                    timestamp = networkMsg.timestamp,
                    state = MessageState.DELIVERED
                )
                repo.add(meshMsg, myNodeId)
                refreshMessages()
            }
        }
    }

    /**
     * دالة لإرسال رسالة جديدة
     */
    fun sendMessage(content: String) {
        if (content.isBlank()) return

        val timestamp = System.currentTimeMillis()
        val messageId = UUID.randomUUID().toString()

        // 1. إرسال عبر الشبكة
        NetworkService.getInstance().sendMessage(content)

        // 2. حفظ في المستودع المحلي كرسالة صادرة
        val meshMsg = MeshMessage(
            messageId = messageId,
            senderNodeId = myNodeId,
            payload = content,
            timestamp = timestamp,
            state = MessageState.DELIVERED
        )
        repo.add(meshMsg, myNodeId)
        
        refreshMessages()
    }

    fun refreshMessages() {
        val allMeshMessages = repo.getAll()
        val chatMessages = allMeshMessages.map { meshMsg ->
            ChatMessage(
                messageId = meshMsg.messageId,
                senderNodeId = meshMsg.senderNodeId,
                senderName = if (meshMsg.senderNodeId == myNodeId) "Me" else "Node ${meshMsg.senderNodeId.take(4)}",
                content = meshMsg.payload,
                timestamp = meshMsg.timestamp
            )
        }
        _messages.clear()
        _messages.addAll(chatMessages)
    }
}
