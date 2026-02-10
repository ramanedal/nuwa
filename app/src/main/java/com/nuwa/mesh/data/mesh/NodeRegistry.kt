/**
 * ملف: NodeRegistry.kt
 * الوظيفة: السجل المركزي لجميع العقد (الجيران) المكتشفة في الشبكة وإدارة سمعتها.
 * تم تعديله لإضافة دالة التحديث الذكي للثقة (updateTrust) والتنظيف التلقائي.
 */
package com.nuwa.mesh.data.mesh

import java.util.concurrent.ConcurrentHashMap

object NodeRegistry {

    private const val NODE_TIMEOUT = 15_000L // 15 ثانية

    private val nodes = ConcurrentHashMap<String, NodePresence>()

    fun update(nodeId: String, hops: Int, status: NodeStatus? = null) {
        val current = nodes[nodeId]
        val newStatus = status ?: current?.status ?: NodeStatus(100, false)
        val currentTrust = current?.trustScore ?: 50
        
        nodes[nodeId] = NodePresence(
            nodeId = nodeId,
            lastSeen = System.currentTimeMillis(),
            hopsAway = hops,
            status = newStatus,
            trustScore = currentTrust,
            isAlive = true
        )
    }

    /**
     * الحصول على عدد القفزات لعقدة معينة.
     */
    fun getHopsTo(nodeId: String): Int {
        return nodes[nodeId]?.hopsAway ?: -1
    }

    /**
     * تحديث الثقة بناءً على جودة الرسالة المستلمة.
     */
    fun updateTrust(nodeId: String, isValid: Boolean) {
        nodes[nodeId]?.let {
            if (isValid) {
                it.trustScore = (it.trustScore + 2).coerceAtMost(100)
            } else {
                it.trustScore = (it.trustScore - 10).coerceAtLeast(0)
            }
        }
    }

    /**
     * إزالة العقد التي لم تظهر لفترة طويلة (Network Healing).
     */
    fun removeStaleNodes(timeout: Long = 15_000) {
        val now = System.currentTimeMillis()
        nodes.entries.removeIf { now - it.value.lastSeen > timeout }
    }

    fun forwarded(nodeId: String) {
        nodes[nodeId]?.let {
            it.forwardedPackets++
            it.trustScore = (it.trustScore + 1).coerceAtMost(100)
        }
    }

    fun dropped(nodeId: String) {
        nodes[nodeId]?.let {
            it.droppedPackets++
            it.trustScore = (it.trustScore - 5).coerceAtLeast(0)
        }
    }

    fun getAliveNodes(): List<NodePresence> {
        val now = System.currentTimeMillis()
        return nodes.values.filter {
            it.isAlive && (now - it.lastSeen < NODE_TIMEOUT)
        }
    }

    fun trusted(): List<NodePresence> =
        nodes.values.filter { it.trustScore >= 60 && it.isAlive }

    fun all(): Collection<NodePresence> = nodes.values

    fun decayTrust() {
        val now = System.currentTimeMillis()
        nodes.values.forEach { node ->
            if (now - node.lastSeen > 10_000) {
                node.trustScore = (node.trustScore - 1).coerceAtLeast(0)
                if (node.trustScore <= 0) {
                    node.isAlive = false
                }
            }
        }
    }
}
