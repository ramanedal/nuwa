package com.nuwa.mesh.core.network

import com.nuwa.mesh.core.network.models.MeshMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MeshRepository {

    private val _messages = MutableStateFlow<List<MeshMessage>>(emptyList())
    val messages: StateFlow<List<MeshMessage>> = _messages

    fun addMessage(message: MeshMessage) {
        _messages.value = _messages.value + message
    }

    fun clear() {
        _messages.value = emptyList()
    }
}
