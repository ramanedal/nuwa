/**
 * ملف: MeshDecision.kt
 * الوظيفة: يمثل القرار المتخذ بخصوص إعادة توجيه حزمة معينة.
 * المحتويات:
 * - shouldForward: هل يجب إعادة التوجيه؟
 * - adjustedTtl: قيمة الـ TTL المعدلة بناءً على حالة الشبكة وقوة الإشارة.
 */
package com.nuwa.mesh.data.mesh

data class MeshDecision(
    val shouldForward: Boolean,
    val adjustedTtl: Int
)
