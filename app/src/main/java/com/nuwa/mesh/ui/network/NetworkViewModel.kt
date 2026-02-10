package com.nuwa.mesh.ui.network

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuwa.mesh.data.mesh.NodeRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class NetworkViewModel : ViewModel() {

    private val _nodes = MutableStateFlow<List<NodeUiState>>(emptyList())
    val nodes = _nodes.asStateFlow()

    private val _state = MutableStateFlow<NetworkState>(NetworkState.Scanning)
    val state = _state.asStateFlow()

    init {
        initializeNetwork()
    }

    private fun initializeNetwork() {
        viewModelScope.launch {
            _state.value = NetworkState.Scanning
            delay(2000)

            _state.value = NetworkState.Linking
            delay(1500)

            _state.value = NetworkState.CalibratingTrust
            delay(1200)

            _state.value = NetworkState.Ready
        }
    }

    fun refreshNodes() {
        _nodes.value = NodeRegistry.all().map {
            NodeUiState(
                nodeId = it.nodeId,
                trustScore = it.trustScore,
                lastSeen = it.lastSeen,
                hopsAway = it.hopsAway,
                batteryLevel = it.status.batteryLevel,
                isCharging = it.status.isCharging
            )
        }
    }
}
