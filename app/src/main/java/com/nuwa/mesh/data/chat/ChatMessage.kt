package com.nuwa.mesh.data.chat

data class ChatMessage(
    val messageId: String,      // UUID
    val senderNodeId: String,
    val senderName: String,
    val content: String,
    val timestamp: Long
)
