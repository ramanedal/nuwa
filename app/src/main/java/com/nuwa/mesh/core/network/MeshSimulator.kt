package com.nuwa.mesh.core.network

import android.util.Log
import com.nuwa.mesh.core.network.models.MeshMessage
import kotlinx.coroutines.*
import java.util.UUID

class MeshSimulator(
    private val scope: CoroutineScope,
    private val onIncomingMessage: (MeshMessage) -> Unit
) {

    private var running = false
    private var localNodeId: String = ""

    fun start(nodeId: String) {
        this.localNodeId = nodeId
        running = true
        Log.d("NUWA-MESH", "Mesh network started for $nodeId")
        // Removed simulated random incoming messages
    }

    fun sendMessage(payload: String) {
        val message = MeshMessage(
            id = UUID.randomUUID().toString(),
            senderNodeId = localNodeId,
            payload = payload,
            hopCount = 0,
            timestamp = System.currentTimeMillis()
        )

        // Show locally
        MeshRepository.addMessage(message)
        
        // In a real implementation, this would broadcast via Bluetooth/Wi-Fi Direct
        propagateMessage(message)
    }

    private fun handleIncomingMessage(message: MeshMessage) {
        onIncomingMessage(message)
    }

    private fun propagateMessage(message: MeshMessage) {
        // Here you would integrate real transport logic
        Log.d("NUWA-MESH", "Message ${message.id} sent to network")
    }

    fun stop() {
        running = false
    }
}
