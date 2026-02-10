package com.nuwa.mesh.ui.screens.home

sealed class NetworkState {
    object Initializing : NetworkState()

    data class Limited(
        val nodeId: String
    ) : NetworkState()

    data class Full(
        val nodeId: String
    ) : NetworkState()
}
