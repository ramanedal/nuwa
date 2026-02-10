/**
 * ملف: MeshDecisionEngine.kt
 * الوظيفة: محرك اتخاذ القرار المركزي لتحديد سلوك إعادة التوجيه.
 * طريقة العمل:
 * - يأخذ معطيات حية عن الحزمة (Packet)، قوة الإشارة (RSSI)، ومستوى البطارية المحلي.
 * - يطبق مجموعة من السياسات لتحديد ما إذا كان يجب إعادة التوجيه وكيفية تعديل عمر الرسالة (TTL).
 * - السياسات:
 *    1. الحفاظ على الطاقة: لا تمرر إذا كانت البطارية ضعيفة.
 *    2. تجنب التكرار غير الضروري: لا تمرر إذا كانت الإشارة قوية جداً (لأن هناك من هو أقرب).
 *    3. التوجيه الذكي: يقلل TTL أكثر كلما كانت الإشارة أضعف لتشجيع المسارات المستقرة.
 */
package com.nuwa.mesh.data.mesh

object MeshDecisionEngine {

    fun decide(
        packet: MeshPacket,
        rssi: Int,
        batteryLevel: Int
    ): MeshDecision {
        // 1. لا تعيد توجيه رسائل النظام إلا إذا كانت الإشارة ممتازة
        if (packet.type == PacketType.SYSTEM && rssi < -65) {
            return MeshDecision(false, 0)
        }

        // 2. إذا كانت البطارية ضعيفة جداً، لا تشارك إلا في حالات الطوارئ القصوى
        if (batteryLevel < 20 && packet.type != PacketType.SOS) {
            return MeshDecision(false, 0)
        }

        // 3. إذا كانت الإشارة قوية جداً، هذا يعني أننا قريبون جداً من المصدر أو من عقدة أخرى ستقوم بالتمرير.
        // الصمت هنا يمنع "الانفجار الإذاعي" (Broadcast Storm).
        if (rssi > -45) {
            return MeshDecision(false, packet.ttl)
        }

        // 4. إشارة متوسطة: سلوك التمرير العادي
        if (rssi in -80..-46) {
            return MeshDecision(true, packet.ttl - 1)
        }

        // 5. إشارة ضعيفة: فرصة أخيرة لتمرير الرسالة، لكن مع عقوبة TTL أكبر
        return MeshDecision(true, packet.ttl - 2)
    }
}
