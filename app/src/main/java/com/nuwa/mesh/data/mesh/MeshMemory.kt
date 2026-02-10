/**
 * ملف: MeshMemory.kt
 * الوظيفة: يمثل "الذاكرة قصيرة المدى" للشبكة لمنع تكرار الرسائل (Anti-looping).
 * طريقة العمل: 
 * - يستخدم ConcurrentHashMap لتخزين معرفات الحزم (Packet IDs) التي تم رؤيتها مسبقاً مع طابع زمني.
 * - يوفر دالة hasSeen للتحقق مما إذا كانت الرسالة قد وصلت مسبقاً لتجنب معالجتها أو إعادة بثها مرة أخرى (منع الدوران اللانهائي).
 * - يتضمن آلية تنظيف دورية (cleanup) لإزالة المعرفات القديمة لضمان عدم استهلاك الذاكرة بشكل مفرط.
 * الأدوات المستخدمة: ConcurrentHashMap لضمان Thread-safety.
 */
package com.nuwa.mesh.data.mesh

import java.util.concurrent.ConcurrentHashMap

object MeshMemory {
    private val seenPackets = ConcurrentHashMap<String, Long>()

    fun hasSeen(packetId: String): Boolean {
        return seenPackets.containsKey(packetId)
    }

    fun markSeen(packetId: String) {
        seenPackets[packetId] = System.currentTimeMillis()
    }
    
    /**
     * Cleans up old packet IDs from memory to prevent it from growing indefinitely.
     */
    fun cleanup(expirationMs: Long = 5 * 60 * 1000) { // Default 5 minutes
        val now = System.currentTimeMillis()
        seenPackets.entries.removeIf {
            now - it.value > expirationMs
        }
    }
}
