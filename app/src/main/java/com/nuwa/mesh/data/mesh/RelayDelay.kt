package com.nuwa.mesh.data.mesh

import kotlin.random.Random

object RelayDelay {

    /**
     * حساب التأخير الزمني قبل إعادة التوجيه لتقليل التصادمات (Jitter).
     * العقد القريبة (TTL عالي) تعيد الإرسال أسرع قليلاً.
     */
    fun compute(ttl: Int): Long {
        val base = 80L
        // كلما قل الـ TTL (زادت القفزات)، زاد التأخير الأساسي قليلاً
        val hops = (5 - ttl).coerceAtLeast(0)
        val jitter = Random.nextLong(0, 120)
        return base * hops + jitter
    }
}
