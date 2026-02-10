package com.nuwa.mesh.data.chat

import com.nuwa.mesh.data.mesh.MessageState
import com.nuwa.mesh.data.mesh.MeshMessage
import com.nuwa.mesh.data.mesh.StoragePolicy
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ملف: ChatRepository.kt
 * الوظيفة: المستودع الموحد لجميع الرسائل في التطبيق.
 */
object ChatRepository {

    private val messages = mutableListOf<MeshMessage>()
    private val _allMessagesFlow = MutableStateFlow<List<MeshMessage>>(emptyList())
    val allMessagesFlow: StateFlow<List<MeshMessage>> = _allMessagesFlow.asStateFlow()

    private const val MAX_MESSAGES_PER_CONTACT = 100

    fun add(message: MeshMessage, myNodeId: String) {
        if (!StoragePolicy.shouldPersist(message, myNodeId)) return

        if (messages.none { it.messageId == message.messageId }) {
            messages.add(message)
            enforceRetentionPolicy(message.senderNodeId)
            // تحديث التدفق لإعلام الواجهات
            _allMessagesFlow.value = messages.sortedBy { it.timestamp }
        }
    }

    private fun enforceRetentionPolicy(contactId: String) {
        val contactMessages = messages.filter { it.senderNodeId == contactId }
        if (contactMessages.size > MAX_MESSAGES_PER_CONTACT) {
            val toRemove = contactMessages.sortedBy { it.timestamp }
                .take(contactMessages.size - MAX_MESSAGES_PER_CONTACT)
            messages.removeAll(toRemove)
        }
    }

    fun getAll(): List<MeshMessage> = messages.sortedBy { it.timestamp }

    fun clear() {
        messages.clear()
        _allMessagesFlow.value = emptyList()
    }
}
