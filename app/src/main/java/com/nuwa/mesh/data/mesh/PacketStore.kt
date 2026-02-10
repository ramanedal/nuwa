package com.nuwa.mesh.data.mesh

import java.util.concurrent.ConcurrentHashMap

object PacketStore {

    private val pendingPackets = ConcurrentHashMap<String, StoredPacket>()

    fun store(packet: MeshPacket) {
        pendingPackets[packet.packetId] = StoredPacket(packet)
    }

    fun all(): List<StoredPacket> {
        return pendingPackets.values.toList()
    }

    fun remove(packetId: String) {
        pendingPackets.remove(packetId)
    }
}
