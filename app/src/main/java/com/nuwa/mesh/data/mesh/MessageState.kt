package com.nuwa.mesh.data.mesh

/**
 * ملف: MessageState.kt
 * الوظيفة: تعريف دورة حياة الرسالة داخل الشبكة المشبكية.
 */
enum class MessageState {
    CREATED,        // أنشأها المستخدم
    ENQUEUED,       // دخلت صندوق الإرسال (Outbox)
    SENDING,        // جارِ الإرسال الآن عبر البلوتوث
    RELAYING,       // تمر عبر جهاز وسيط
    DELIVERED,      // وصلت للمستلم النهائي
    FAILED,         // فشل الإرسال
    EXPIRED         // انتهت صلاحيتها ولم تصل (TTL)
}
