package com.nuwa.mesh.data.mesh

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap

object NeighborsManager {
    private val _neighbors = ConcurrentHashMap<String, Neighbor>()
    private val _neighborsFlow = MutableStateFlow<List<Neighbor>>(emptyList())
    val neighborsFlow: StateFlow<List<Neighbor>> = _neighborsFlow

    private const val TIMEOUT = 30_000L // 30 seconds

    fun updateNeighbor(presence: PresencePacket) {
        _neighbors[presence.nodeId] = Neighbor(
            nodeId = presence.nodeId,
            nodeName = presence.nodeName,
            lastSeen = presence.timestamp
        )
        cleanupAndEmit()
    }

    private fun cleanupAndEmit() {
        val now = System.currentTimeMillis()
        val active = _neighbors.values.filter { now - it.lastSeen < TIMEOUT }
        _neighborsFlow.value = active.sortedBy { it.nodeName }
    }
}
