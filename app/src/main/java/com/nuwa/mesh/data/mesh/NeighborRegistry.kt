package com.nuwa.mesh.data.mesh

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap

object NeighborRegistry {

    private val neighbors = ConcurrentHashMap<String, Neighbor>()
    private val _neighborsFlow = MutableStateFlow<List<Neighbor>>(emptyList())
    val neighborsFlow: StateFlow<List<Neighbor>> = _neighborsFlow

    fun update(packet: PresencePacket) {
        neighbors[packet.nodeId] = Neighbor(
            nodeId = packet.nodeId,
            nodeName = packet.nodeName,
            lastSeen = packet.timestamp
        )
        cleanup()
    }

    fun cleanup() {
        val now = System.currentTimeMillis()
        val active = neighbors.values.filter {
            now - it.lastSeen < 10_000 // نشط خلال 10 ثوانٍ
        }
        _neighborsFlow.value = active.sortedBy { it.nodeName }
    }

    fun getActive(): List<Neighbor> {
        cleanup()
        return _neighborsFlow.value
    }
}
