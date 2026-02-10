package com.nuwa.mesh.ui.screens.home

sealed class NetworkInitState {
    object Idle : NetworkInitState()
    object CheckingBluetooth : NetworkInitState()
    object BluetoothDisabled : NetworkInitState()
    object PermissionsMissing : NetworkInitState() // حالة جديدة لنقص الصلاحيات
    object StartingBluetooth : NetworkInitState()
    object CreatingNode : NetworkInitState()
    object DiscoveringPeers : NetworkInitState()
    object SelectingRelay : NetworkInitState()
    object MeshFormed : NetworkInitState()
    
    data class Limited(val nodeId: String) : NetworkInitState()
    data class Full(val nodeId: String) : NetworkInitState()
}
