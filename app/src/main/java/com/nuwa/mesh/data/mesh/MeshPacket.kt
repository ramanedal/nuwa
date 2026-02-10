package com.nuwa.mesh.data.mesh

/**
 * ملف: MeshPacket.kt
 * الوظيفة: يمثل "مغلف" البيانات الذي ينتقل عبر الشبكة.
 * المبدأ: فصل النقل (Transport) عن الفهم (Interpretation).
 */
data class MeshPacket(
    val packetId: String,
    val sourceNodeId: String,
    val targetNodeId: String?, // null يعني Broadcast (للجميع)
    val payload: ByteArray,    // البيانات مشفرة (Encrypted)
    val ttl: Int,              // مدة الحياة (Hops)
    val type: PacketType = PacketType.CHAT,
    val scope: MessageScope = MessageScope.BROADCAST,
    val priority: MessagePriority = MessagePriority.NORMAL,
    val senderStatus: NodeStatus? = null,
    val signature: ByteArray? = null, // التوقيع الرقمي للمرسل
    val timestamp: Long = System.currentTimeMillis()
) {
    /**
     * هل هذه الحزمة موجهة لي؟
     */
    fun isForMe(myNodeId: String): Boolean {
        return targetNodeId == myNodeId
    }

    /**
     * هل هذه الحزمة عامة (مثل SOS أو إشارة وجود)؟
     */
    fun isBroadcast(): Boolean {
        return targetNodeId == null
    }
}
