package com.nuwa.mesh.data.mesh

object EnergyPolicy {

    fun canRelay(status: NodeStatus): Boolean {
        return status.isCharging || status.batteryLevel > 30
    }
}
