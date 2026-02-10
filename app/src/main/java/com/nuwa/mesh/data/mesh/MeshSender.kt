package com.nuwa.mesh.data.mesh

import com.google.gson.Gson

object MeshSender {
    private val gson = Gson()

    fun encode(packet: MeshPacket): ByteArray {
        return gson.toJson(packet).toByteArray()
    }
    
    fun decode(data: ByteArray): MeshPacket? {
        return try {
            val json = String(data)
            gson.fromJson(json, MeshPacket::class.java)
        } catch (e: Exception) {
            null
        }
    }
}
