package com.nuwa.mesh.data.mesh

import java.util.UUID

object MeshMessageFactory {

    fun direct(
        fromNodeId: String,
        toNodeId: String,
        message: String
    ): MeshPacket {
        return MeshPacket(
            packetId = UUID.randomUUID().toString(),
            sourceNodeId = fromNodeId,
            scope = MessageScope.DIRECT,
            targetNodeId = toNodeId,
            payload = message.toByteArray(),
            ttl = 5,
            type = PacketType.CHAT
        )
    }

    fun broadcast(
        fromNodeId: String,
        message: String
    ): MeshPacket {
        return MeshPacket(
            packetId = UUID.randomUUID().toString(),
            sourceNodeId = fromNodeId,
            scope = MessageScope.BROADCAST,
            targetNodeId = null,
            payload = message.toByteArray(),
            ttl = 5,
            type = PacketType.CHAT
        )
    }
}
