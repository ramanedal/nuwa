package com.nuwa.mesh.data.mesh

import com.nuwa.mesh.data.mesh.NodePresence
import kotlin.math.max

/**
 * ملف: TrustEvaluator.kt
 * الوظيفة: المحرك الرياضي لتقييم الثقة الناشئة (Trust Emergence).
 */
object TrustEvaluator {

    fun score(node: NodePresence): Float {
        val stability = (node.seenCount.coerceAtMost(50) / 50f)
        val signal = ((node.rssi + 100).coerceIn(0, 40) / 40f)
        val totalInteractions = node.forwardedPackets + node.droppedPackets
        val behavior = if (totalInteractions > 0) {
            max(0f, (node.forwardedPackets - node.droppedPackets).toFloat()) / totalInteractions
        } else {
            0.5f 
        }
        return (0.4f * stability) + (0.3f * signal) + (0.3f * behavior)
    }
}
