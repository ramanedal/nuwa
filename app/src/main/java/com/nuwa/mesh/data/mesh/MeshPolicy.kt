package com.nuwa.mesh.data.mesh

object MeshPolicy {

    /**
     * تحديد ما إذا كانت العقدة الحالية يجب أن تقوم بإعادة التوجيه بناءً على 
     * أولوية الرسالة وحالة البطارية المحلية.
     */
    fun shouldRelay(packet: MeshPacket, status: NodeStatus): Boolean {
        // رسائل الاستغاثة يتم تمريرها دائماً مهما كانت حالة البطارية
        if (packet.type == PacketType.SOS || packet.priority == MessagePriority.HIGH) return true
        
        // رسائل الطوارئ تتطلب بطارية > 20%
        if (packet.scope == MessageScope.EMERGENCY) return status.batteryLevel > 20

        // الرسائل العادية تتطلب بطارية > 40% للحفاظ على العقدة
        return status.batteryLevel > 40
    }
}
