/**
 * ملف: SosMemory.kt
 * الوظيفة: مستودع خاص لرسائل الاستغاثة (SOS) لضمان بقائها في الشبكة لأطول فترة ممكنة.
 * طريقة العمل:
 * - يحتفظ بسجل لرسائل SOS النشطة في ذاكرة مؤقتة.
 * - يمنع نسيان رسائل SOS بسرعة كما يحدث مع الرسائل العادية.
 * - يوفر آلية للتحقق مما إذا كانت صرخة الاستغاثة قد تم استقبالها مسبقاً للتعامل معها بوضع "الانتشار العدواني".
 * الأدوات المستخدمة: LinkedHashMap للحفاظ على الترتيب والحد من الحجم إذا لزم الأمر.
 */
package com.nuwa.mesh.data.mesh

object SosMemory {

    private val activeSos = mutableMapOf<String, MeshPacket>()

    /**
     * تخزين رسالة SOS في الذاكرة الخاصة.
     */
    fun store(packet: MeshPacket) {
        activeSos[packet.packetId] = packet
    }

    /**
     * استرجاع جميع رسائل الاستغاثة المخزنة حالياً.
     */
    fun all(): List<MeshPacket> = activeSos.values.toList()

    /**
     * التحقق مما إذا كانت هذه الرسالة معروفة مسبقاً كرسالة SOS.
     */
    fun has(packetId: String): Boolean {
        return activeSos.containsKey(packetId)
    }

    /**
     * تنظيف الرسائل القديمة جداً لتوفير المساحة (اختياري).
     */
    fun cleanup() {
        // يمكن إضافة منطق تنظيف بناءً على الوقت هنا
    }
}
