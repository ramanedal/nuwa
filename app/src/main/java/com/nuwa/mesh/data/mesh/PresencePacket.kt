package com.nuwa.mesh.data.mesh

data class PresencePacket(
    val nodeId: String,
    val nodeName: String,
    val timestamp: Long
)
