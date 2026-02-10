package com.nuwa.mesh.data.mesh

/**
 * ملف: StoragePolicy.kt
 * الوظيفة: تحديد قواعد التخزين والحذف التلقائي للرسائل لضمان كفاءة النظام.
 */
object StoragePolicy {

    private const val SECOND = 1000L
    private const val MINUTE = 60 * SECOND
    private const val HOUR = 60 * MINUTE
    private const val DAY = 24 * HOUR

    /**
     * هل يجب تخزين هذه الرسالة بشكل دائم؟
     */
    fun shouldPersist(message: MeshMessage, myNodeId: String): Boolean {
        return when (message.state) {
            MessageState.DELIVERED -> {
                // نخزنها فقط إذا كانت مرسلة لي أو أنا مرسلها
                message.targetNodeId == myNodeId || message.senderNodeId == myNodeId || message.isSos()
            }
            MessageState.EXPIRED -> false // لا نخزن الرسائل المنتهية
            MessageState.FAILED -> message.isSos() // نخزن فشل الـ SOS لأهميته
            else -> true // الحالات التشغيلية (مثل ENQUEUED) تخزن مؤقتاً
        }
    }

    /**
     * تحديد مدة الاحتفاظ بالرسالة قبل حذفها تلقائياً.
     */
    fun getRetentionPeriod(message: MeshMessage): Long {
        return when {
            message.isSos() -> 30 * DAY
            message.isUserMessage() -> 7 * DAY
            else -> 6 * HOUR // الرسائل التشغيلية تحذف بسرعة
        }
    }
}
