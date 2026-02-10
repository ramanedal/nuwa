/**
 * ملف: MeshChunk.kt
 * الوظيفة: يمثل قطعة واحدة من رسالة مشفرة ومقسمة.
 * الوظيفة:
 * - يحمل معرف الرسالة الأصلية (packetId) لربط القطع ببعضها.
 * - يحمل رقم القطعة (index) وإجمالي القطع (total) لضمان الترتيب والاكتمال.
 * - يحمل البيانات الخام (data) كجزء من النص المشفر.
 */
package com.nuwa.mesh.data.mesh

data class MeshChunk(
    val packetId: String,
    val index: Int,
    val total: Int,
    val data: String
)
