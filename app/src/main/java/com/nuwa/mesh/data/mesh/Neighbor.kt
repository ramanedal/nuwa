package com.nuwa.mesh.data.mesh

data class Neighbor(
    val nodeId: String,
    var nodeName: String?,
    var lastSeen: Long,
    var rssi: Int = 0
)
