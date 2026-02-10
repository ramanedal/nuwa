package com.nuwa.mesh.data.mesh

import com.nuwa.mesh.security.NodeTrust
import java.util.concurrent.ConcurrentHashMap

/**
 * ملف: TrustMemory.kt
 * الوظيفة: ذاكرة تخزين مؤقت لدرجات الثقة الخاصة بالعقد القريبة.
 */
object TrustMemory {

    private val trustMap = ConcurrentHashMap<String, NodeTrust>()

    fun get(nodeId: String): NodeTrust {
        return trustMap.getOrPut(nodeId) { NodeTrust(nodeId) }
    }

    /**
     * تحديث الثقة عند رؤية العقدة بشكل طبيعي.
     */
    fun updateSeen(nodeId: String) {
        val trust = get(nodeId)
        trust.lastSeen = System.currentTimeMillis()
        if (trust.score < 100) {
            trust.score += 1
        }
    }

    /**
     * مكافأة العقدة عند قيامها بإعادة توجيه (Relay) ناجح أو مفيد.
     */
    fun onValidRelay(nodeId: String) {
        val trust = get(nodeId)
        trust.score = (trust.score + 2).coerceAtMost(100)
    }

    /**
     * عقوبة السلوك المشبوه (مثل تكرار رسائل منتهية أو إغراق الشبكة).
     */
    fun onSuspiciousBehavior(nodeId: String) {
        val trust = get(nodeId)
        trust.score = (trust.score - 5).coerceAtLeast(0)
    }

    /**
     * مراقبة سوء استخدام رسائل الطوارئ.
     */
    fun markEmergency(nodeId: String) {
        val trust = get(nodeId)
        trust.emergencyAbuseCount += 1
        if (trust.emergencyAbuseCount > 3) {
            trust.score = (trust.score - 10).coerceAtLeast(0)
        }
    }

    fun isTrusted(nodeId: String): Boolean {
        return get(nodeId).score >= 20
    }
    
    fun resetAbuseCount() {
        trustMap.values.forEach { it.emergencyAbuseCount = 0 }
    }
    
    fun getAllTrustScores(): Map<String, Int> {
        return trustMap.mapValues { it.value.score }
    }
}
