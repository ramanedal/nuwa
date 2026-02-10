package com.nuwa.mesh.data.mesh

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object MeshFailureSimulator {

    private val scope = CoroutineScope(Dispatchers.Default)

    /**
     * محاكاة سقوط عقدة عشوائية لاختبار مرونة الشبكة.
     */
    fun startAutoFailure() {
        scope.launch {
            while (true) {
                delay(20_000) // كل 20 ثانية
                val aliveNodes = NodeRegistry.all().filter { it.isAlive }
                if (aliveNodes.size > 1) {
                    val victim = aliveNodes.shuffled().first()
                    // محاكاة السقوط بتقليل الثقة وتغيير الحالة
                    victim.isAlive = false
                    victim.trustScore = 0
                }
            }
        }
    }
    
    fun randomDrop() {
        val aliveNodes = NodeRegistry.all().filter { it.isAlive }
        if (aliveNodes.isNotEmpty()) {
            val victim = aliveNodes.shuffled().first()
            victim.isAlive = false
        }
    }
}
