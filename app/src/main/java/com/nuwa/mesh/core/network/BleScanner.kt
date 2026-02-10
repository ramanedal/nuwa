package com.nuwa.mesh.core.network

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.content.Context
import com.nuwa.mesh.core.network.models.BleNode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class BleScanner(
    context: Context
) {
    private val bluetoothManager =
        context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager

    private val scanner = bluetoothManager.adapter.bluetoothLeScanner

    private val _foundDevices = MutableStateFlow<List<BleNode>>(emptyList())
    val foundDevices = _foundDevices.asStateFlow()

    private val scanCallback = object : ScanCallback() {
        @SuppressLint("MissingPermission")
        override fun onScanResult(
            callbackType: Int,
            result: ScanResult
        ) {
            val device = result.device ?: return
            // Many devices return null name initially in scan results
            val name = device.name ?: "Unknown NUWA Node"

            // Logic filter: We want to discover NUWA nodes
            // In a real scenario, we might check for a specific Service UUID
            // but for this stage, we'll look for a name prefix or just record all for simulation
            if (!name.startsWith("NUWA", ignoreCase = true) && name != "Unknown NUWA Node") return

            val node = BleNode(
                address = device.address,
                name = name,
                rssi = result.rssi
            )

            _foundDevices.update { old ->
                if (old.any { it.address == node.address }) {
                    // Update RSSI if already exists
                    old.map { if (it.address == node.address) node else it }
                } else {
                    old + node
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        _foundDevices.value = emptyList() // Clear previous results
        scanner?.startScan(scanCallback)
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        scanner?.stopScan(scanCallback)
    }
}
