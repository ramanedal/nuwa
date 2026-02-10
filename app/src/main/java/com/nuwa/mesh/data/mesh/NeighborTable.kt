package com.nuwa.mesh.data.mesh

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.concurrent.ConcurrentHashMap

object NeighborTable {

    private val neighbors = ConcurrentHashMap<String, Neighbor>()
    private val _neighborsFlow = MutableStateFlow<List<Neighbor>>(emptyList())
    val neighborsFlow: StateFlow<List<Neighbor>> = _neighborsFlow

    fun update(nodeId: String, rssi: Int, name: String? = null) {
        val existing = neighbors[nodeId]
        if (existing != null) {
            existing.lastSeen = System.currentTimeMillis()
            existing.rssi = rssi
            if (name != null) existing.nodeName = name
        } else {
            neighbors[nodeId] = Neighbor(
                nodeId = nodeId,
                nodeName = name,
                lastSeen = System.currentTimeMillis(),
                rssi = rssi
            )
        }
        cleanup()
    }

    fun cleanup(timeoutMs: Long = 10_000) {
        val now = System.currentTimeMillis()
        val changed = neighbors.entries.removeIf {
            now - it.value.lastSeen > timeoutMs
        }
        
        // تحديث الـ Flow للمراقبين (UI)
        _neighborsFlow.value = neighbors.values
            .sortedBy { it.nodeName ?: it.nodeId }
    }

    fun getAll(): List<Neighbor> = neighbors.values.toList()
}
