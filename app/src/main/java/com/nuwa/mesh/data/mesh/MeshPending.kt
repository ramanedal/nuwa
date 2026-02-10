package com.nuwa.mesh.data.mesh

import java.util.concurrent.ConcurrentHashMap

object MeshPending {

    val pending = ConcurrentHashMap<String, Long>()

    fun markPending(packetId: String) {
        pending[packetId] = System.currentTimeMillis()
    }

    fun clear(packetId: String) {
        pending.remove(packetId)
    }

    fun isPending(packetId: String): Boolean {
        return pending.containsKey(packetId)
    }
}
