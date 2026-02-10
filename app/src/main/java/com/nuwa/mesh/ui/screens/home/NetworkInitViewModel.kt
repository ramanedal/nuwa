package com.nuwa.mesh.ui.screens.home

import android.bluetooth.BluetoothAdapter
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nuwa.mesh.core.network.BleScanner
import com.nuwa.mesh.core.network.BluetoothController
import com.nuwa.mesh.core.network.NetworkService
import com.nuwa.mesh.core.network.models.BleNode
import com.nuwa.mesh.data.IdentityDataStore
import com.nuwa.mesh.data.NetworkMode
import com.nuwa.mesh.data.ble.BleAdvertiser
import com.nuwa.mesh.data.mesh.*
import com.nuwa.mesh.security.KeyManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class NetworkInitViewModel(
    private val identityStore: IdentityDataStore,
    private val bluetoothController: BluetoothController,
    private val meshManager: MeshManager
) : ViewModel() {

    private val networkService = NetworkService.getInstance()
    private val advertiser = BleAdvertiser(BluetoothAdapter.getDefaultAdapter())

    val state = meshManager.networkState
    val foundNodes = meshManager.foundNodes

    init {
        initialize()
    }

    fun initialize() {
        viewModelScope.launch {
            if (!bluetoothController.isBluetoothSupported()) {
                meshManager.updateState(NetworkInitState.Limited("Device Unsupported"))
                return@launch
            }

            if (!bluetoothController.hasAllPermissions()) {
                meshManager.updateState(NetworkInitState.PermissionsMissing)
                return@launch
            }

            if (!bluetoothController.isBluetoothEnabled()) {
                meshManager.updateState(NetworkInitState.BluetoothDisabled)
                return@launch
            }

            startNetworkProcess()
        }
    }

    fun requestEnableBluetooth() {
        viewModelScope.launch {
            meshManager.updateState(NetworkInitState.StartingBluetooth)
            bluetoothController.enableBluetooth()
            delay(2000)
            if (bluetoothController.isBluetoothEnabled()) {
                initialize()
            } else {
                meshManager.updateState(NetworkInitState.BluetoothDisabled)
            }
        }
    }

    private suspend fun startNetworkProcess() {
        val identity = identityStore.identityFlow.first() ?: return
        val permissionsDone = identityStore.permissionsDoneFlow().first()
        val userLimitedChoice = identityStore.limitedModeFlow().first()

        meshManager.updateState(NetworkInitState.CreatingNode)
        delay(500)

        // نطلب من المدير بدء عملية اكتشاف الأجهزة
        meshManager.startNetwork(identity.nodeId)
        delay(5000)

        meshManager.updateState(NetworkInitState.MeshFormed)
        
        if (bluetoothController.hasAllPermissions()) {
            advertiser.startAdvertising(identity.nodeId)
        }
        
        delay(1000)

        val mode = if (permissionsDone && !userLimitedChoice) {
            NetworkMode.FULL
        } else {
            NetworkMode.LIMITED
        }

        identityStore.setNetworkMode(mode)
        networkService.start(mode, identity.nodeId)

        meshManager.updateState(
            if (mode == NetworkMode.FULL) NetworkInitState.Full(identity.nodeId)
            else NetworkInitState.Limited(identity.nodeId)
        )
    }

    override fun onCleared() {
        meshManager.stopNetwork()
        advertiser.stopAdvertising()
        super.onCleared()
    }
}

class NetworkInitViewModelFactory(
    private val identityStore: IdentityDataStore,
    private val bluetoothController: BluetoothController,
    private val bleScanner: BleScanner
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NetworkInitViewModel::class.java)) {
            val meshManager = MeshManager.getInstance(
                scanner = bleScanner,
                neighborsManager = NeighborsManager,
                router = MeshRouter(
                    myNodeId = "temp_id",
                    advertiser = BleAdvertiser(BluetoothAdapter.getDefaultAdapter()),
                    getCurrentStatus = { NodeStatus(100, false) },
                    onMessage = { }
                ),
                sender = MeshSender
            )
            @Suppress("UNCHECKED_CAST")
            return NetworkInitViewModel(identityStore, bluetoothController, meshManager) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
