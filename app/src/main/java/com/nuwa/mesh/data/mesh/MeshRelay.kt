package com.nuwa.mesh.data.mesh

object MeshRelay {

    fun retryForward(send: (MeshPacket) -> Unit) {
        val now = System.currentTimeMillis()

        PacketStore.all().forEach { stored ->
            if (stored.retries >= 3) return@forEach
            if (now - stored.lastAttempt < 10_000) return@forEach

            val packet = stored.packet.copy(ttl = stored.packet.ttl - 1)

            send(packet)

            stored.retries++
            stored.lastAttempt = now

            if (packet.ttl <= 0) {
                PacketStore.remove(packet.packetId)
            }
        }
    }
}
