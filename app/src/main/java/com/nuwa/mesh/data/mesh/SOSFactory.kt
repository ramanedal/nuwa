/**
 * ملف: SOSFactory.kt
 * الوظيفة: مصنع لإنشاء حزم الاستغاثة (SOS Packets).
 * طريقة العمل:
 * - يقوم بإنشاء MeshPacket من نوع SOS.
 * - يمنح حزم الاستغاثة TTL مرتفعاً (12 قفزة) لضمان وصول الصرخة لأبعد نقطة ممكنة في الشبكة.
 * - يولد معرفاً فريداً (UUID) لكل صرخة استغاثة.
 */
package com.nuwa.mesh.data.mesh

import java.util.UUID

object SOSFactory {

    fun create(
        sourceNodeId: String,
        message: String
    ): MeshPacket {
        return MeshPacket(
            packetId = UUID.randomUUID().toString(),
            sourceNodeId = sourceNodeId,
            targetNodeId = null, // SOS دائماً Broadcast للجميع
            payload = message.toByteArray(),
            ttl = 12, // أعلى من المعدل الطبيعي لضمان الانتشار الواسع
            scope = MessageScope.EMERGENCY,
            priority = MessagePriority.HIGH,
            type = PacketType.SOS
        )
    }
}
