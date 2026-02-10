package com.nuwa.mesh.ui.network

sealed class NetworkState {
    object Scanning : NetworkState()
    object Linking : NetworkState()
    object CalibratingTrust : NetworkState()
    object Ready : NetworkState()
}
