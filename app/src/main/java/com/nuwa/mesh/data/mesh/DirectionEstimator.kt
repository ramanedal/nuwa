package com.nuwa.mesh.data.mesh

object DirectionEstimator {

    /**
     * تقدير ما إذا كان ينبغي إعادة التوجيه بناءً على القرب من المصدر.
     * الفكرة: لا ترسل الرسالة إلى عقدة هي بالفعل أقرب إلى المصدر منك.
     */
    fun shouldForward(
        packetSource: String,
        currentNode: String,
        neighbor: NodePresence
    ): Boolean {
        val hopsToSource = NodeRegistry.getHopsTo(packetSource)
        // إذا لم نكن نعرف المسافة للمصدر، نفترض القبول مؤقتاً
        if (hopsToSource == -1) return true
        
        // أرسل فقط لمن هو "أبعد" عن المصدر من موضعنا الحالي (أو على الأقل ليس أقرب بشكل مريب)
        return neighbor.hopsAway >= hopsToSource
    }
}
