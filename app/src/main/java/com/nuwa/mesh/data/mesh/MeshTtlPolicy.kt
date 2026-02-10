/**
 * ملف: MeshTtlPolicy.kt
 * الوظيفة: محرك اتخاذ القرار لعمر الرسالة (TTL) وكيفية انتشارها.
 * طريقة العمل:
 * - يحدد القيمة الابتدائية للـ TTL بناءً على أهمية الرسالة (SOS تأخذ أعلى قيمة).
 * - يطبق منطق التخفيض الذكي عند إعادة التوجيه:
 *    - إذا كانت الإشارة قوية (RSSI > -70)، يتم إنقاص TTL بمقدار 1 فقط لضمان انتشار أبعد عبر مسارات موثوقة.
 *    - إذا كانت الإشارة ضعيفة، يتم إنقاص TTL بمقدار 2 لتقليل الضجيج الناتج عن المسارات غير المستقرة.
 */
package com.nuwa.mesh.data.mesh

object MeshTtlPolicy {

    /**
     * القيمة الابتدائية لعدد القفزات المسموح بها.
     */
    fun initial(type: PacketType): Int {
        return when (type) {
            PacketType.SOS -> 7      // استغاثة: تنتشر لـ 7 قفزات
            PacketType.CHAT -> 4     // دردشة: تنتشر لـ 4 قفزات
            PacketType.SYSTEM -> 2   // نظام: تنتشر لـ 2 قفزات فقط
        }
    }

    /**
     * حساب الـ TTL الجديد عند إعادة التوجيه بناءً على جودة الإشارة.
     */
    fun forward(currentTtl: Int, signalStrength: Int): Int {
        return if (signalStrength > -70) {
            currentTtl - 1
        } else {
            currentTtl - 2
        }
    }
}
