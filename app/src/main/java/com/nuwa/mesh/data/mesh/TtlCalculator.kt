package com.nuwa.mesh.data.mesh

object TtlCalculator {

    fun calculate(nodeCount: Int): Int {
        return when {
            nodeCount <= 3 -> 3
            nodeCount <= 6 -> 2
            else -> 1
        }
    }
}
