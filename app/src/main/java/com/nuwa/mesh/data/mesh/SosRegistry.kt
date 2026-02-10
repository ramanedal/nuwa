/**
 * ملف: SosRegistry.kt
 * الوظيفة: سجل حركي لرسائل الاستغاثة النشطة في محيط الجهاز.
 * طريقة العمل:
 * - يستخدم ConcurrentHashMap لتخزين رسائل SOS المكتشفة.
 * - يضمن عدم معالجة نفس صرخة الاستغاثة مرتين (Anti-duplicate).
 * - يوفر قائمة كاملة برسائل الطوارئ ليعرضها الـ UI بشكل بارز ومستمر.
 */
package com.nuwa.mesh.data.mesh

import java.util.concurrent.ConcurrentHashMap

object SosRegistry {

    private val activeSos = ConcurrentHashMap<String, MeshPacket>()

    /**
     * تسجيل صرخة استغاثة جديدة في السجل.
     */
    fun mark(packet: MeshPacket) {
        activeSos[packet.packetId] = packet
    }

    /**
     * استرجاع جميع صرخات الاستغاثة النشطة حالياً.
     */
    fun getAll(): List<MeshPacket> = activeSos.values.toList()

    /**
     * تنظيف السجل من الرسائل القديمة (اختياري).
     */
    fun clearOld(timeoutMs: Long = 60 * 60 * 1000) { // ساعة مثلاً
        val now = System.currentTimeMillis()
        activeSos.entries.removeIf { now - it.value.timestamp > timeoutMs }
    }
}
