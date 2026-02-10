package com.nuwa.mesh.core.network.models

data class MeshMessage(
    val id: String,
    val senderNodeId: String,
    val payload: String,
    val hopCount: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
) {
    fun isSos(): Boolean = payload.contains("SOS", ignoreCase = true)
    
    fun isUserMessage(): Boolean = !isSos()
}
