package com.nuwa.mesh.data.mesh

data class NodeStatus(
    val batteryLevel: Int,   // 0..100
    val isCharging: Boolean
)
