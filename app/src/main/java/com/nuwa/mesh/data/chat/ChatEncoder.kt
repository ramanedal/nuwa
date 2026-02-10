package com.nuwa.mesh.data.chat

import com.google.gson.Gson
import com.nuwa.mesh.data.mesh.MeshCrypto
import com.nuwa.mesh.data.mesh.MeshPacket
import com.nuwa.mesh.data.mesh.MessageScope
import java.util.UUID

object ChatEncoder {

    private val gson = Gson()

    fun toPacket(
        chat: ChatMessage,
        sourceNodeId: String,
        targetNodeId: String? = null,
        ttl: Int = 5
    ): MeshPacket {
        val jsonPayload = gson.toJson(chat)
        
        val securedPayload = MeshCrypto.obfuscateForBroadcast(jsonPayload.toByteArray())

        return MeshPacket(
            packetId = UUID.randomUUID().toString(),
            sourceNodeId = sourceNodeId,
            targetNodeId = targetNodeId,
            payload = securedPayload,
            ttl = ttl
        )
    }

    /**
     * Decodes a ChatMessage from a MeshPacket, applying deobfuscation.
     */
    fun fromPacket(packet: MeshPacket): ChatMessage? {
        return try {
            val clearText = String(MeshCrypto.obfuscateForBroadcast(packet.payload))
            gson.fromJson(clearText, ChatMessage::class.java)
        } catch (e: Exception) {
            null
        }
    }

    fun fromPayload(payload: String): ChatMessage {
        return gson.fromJson(payload, ChatMessage::class.java)
    }
}
