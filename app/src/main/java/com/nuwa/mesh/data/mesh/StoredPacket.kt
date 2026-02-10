package com.nuwa.mesh.data.mesh

data class StoredPacket(
    val packet: MeshPacket,
    var retries: Int = 0,
    var lastAttempt: Long = 0L
)
