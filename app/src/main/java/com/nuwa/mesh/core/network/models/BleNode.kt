package com.nuwa.mesh.core.network.models

data class BleNode(
    val address: String,
    val name: String,
    val rssi: Int
) {
    val distanceScore: Int
        get() = rssi
}
