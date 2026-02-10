package com.nuwa.mesh.data.mesh

import java.util.UUID

/**
 * ملف: MeshMessage.kt
 * الوظيفة: الكائن الأساسي للرسالة في الشبكة المشبكية مع تتبع حالتها.
 */
data class MeshMessage(
    val messageId: String = UUID.randomUUID().toString(),
    val senderNodeId: String,
    val payload: String,
    val timestamp: Long = System.currentTimeMillis(),
    val ttl: Int = 5, // عدد القفزات الأقصى (Time To Live)
    var state: MessageState = MessageState.CREATED,
    val targetNodeId: String? = null // المستهدف (null يعني بث عام للكل)
) {
    fun isSos(): Boolean = payload.contains("SOS", ignoreCase = true)
    
    fun isUserMessage(): Boolean = !isSos() // حالياً نعتبر كل ما ليس SOS هو رسالة مستخدم
}
