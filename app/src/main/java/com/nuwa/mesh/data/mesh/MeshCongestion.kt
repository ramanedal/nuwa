/**
 * ملف: MeshCongestion.kt
 * الوظيفة: محرك مراقبة الازدحام المحلي للشبكة (Congestion Control).
 * طريقة العمل:
 * - يقوم بحساب عدد الرسائل التي تم تمريرها خلال نافذة زمنية قصيرة (1 ثانية).
 * - يساعد العقدة على فهم ما إذا كان المحيط اللاسلكي مزدحماً أم هادئاً.
 * - يوفر مؤشر "isBusy" لاتخاذ قرارات بخصوص تقليل أو إيقاف تمرير الرسائل غير الضرورية للحفاظ على استقرار الشبكة.
 */
package com.nuwa.mesh.data.mesh

object MeshCongestion {

    private var recentForwarded = 0
    private var windowStart = System.currentTimeMillis()

    /**
     * تسجيل عملية تمرير رسالة لتحديث إحصائيات الازدحام.
     */
    fun recordForward() {
        val now = System.currentTimeMillis()
        if (now - windowStart > 1000) { // نافذة زمنية قدرها ثانية واحدة
            recentForwarded = 0
            windowStart = now
        }
        recentForwarded++
    }

    /**
     * التحقق مما إذا كانت الشبكة المحلية مزدحمة بناءً على حد معين.
     */
    fun isBusy(limit: Int = 10): Boolean {
        val now = System.currentTimeMillis()
        // إعادة ضبط النافذة إذا مرت فترة صمت طويلة
        if (now - windowStart > 1000) {
            recentForwarded = 0
            windowStart = now
        }
        return recentForwarded >= limit
    }
}
