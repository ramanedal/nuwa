package com.nuwa.mesh.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nuwa.mesh.core.network.BleScanner
import com.nuwa.mesh.core.network.BluetoothController
import com.nuwa.mesh.core.network.models.BleNode
import com.nuwa.mesh.data.IdentityDataStore
import com.nuwa.mesh.ui.theme.*

@Composable
fun NetworkInitScreen(
    onContinue: () -> Unit,
    onGoToPermissions: () -> Unit
) {
    val context = LocalContext.current
    val identityStore = remember { IdentityDataStore(context) }
    val bluetoothController = remember { BluetoothController(context) }
    val bleScanner = remember { BleScanner(context) }
    
    val viewModel: NetworkInitViewModel = viewModel(
        factory = NetworkInitViewModelFactory(identityStore, bluetoothController, bleScanner)
    )
    val state by viewModel.state.collectAsState()
    val foundNodes by viewModel.foundNodes.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.initialize()
    }

    LaunchedEffect(state) {
        if (state is NetworkInitState.PermissionsMissing) {
            onGoToPermissions()
        }
    }

    when (val currentState = state) {
        is NetworkInitState.BluetoothDisabled -> BluetoothDisabledUI {
            viewModel.requestEnableBluetooth()
        }
        is NetworkInitState.Limited -> StatusLayout(
            title = "Operating in Limited Mode",
            nodeId = currentState.nodeId,
            mode = "Limited",
            foundNodes = foundNodes,
            onContinue = onContinue
        )
        is NetworkInitState.Full -> StatusLayout(
            title = "Network Ready",
            nodeId = currentState.nodeId,
            mode = "Full Mesh",
            foundNodes = foundNodes,
            onContinue = onContinue
        )
        else -> InitializingUI(statusText(currentState), foundNodes)
    }
}

private fun statusText(state: NetworkInitState): String =
    when (state) {
        NetworkInitState.Idle -> "Initializing System…"
        NetworkInitState.CheckingBluetooth -> "Checking Bluetooth…"
        NetworkInitState.StartingBluetooth -> "Starting Bluetooth…"
        NetworkInitState.CreatingNode -> "Creating Mesh Node…"
        NetworkInitState.DiscoveringPeers -> "Searching for Nearby Nodes…"
        NetworkInitState.SelectingRelay -> "Connecting to Peers…"
        NetworkInitState.MeshFormed -> "Finalizing Network…"
        else -> "Working…"
    }

@Composable
fun InitializingUI(message: String, foundNodes: List<BleNode>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = Primary, modifier = Modifier.size(48.dp))
        Spacer(modifier = Modifier.height(32.dp))
        Text(
            text = message,
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        if (foundNodes.isNotEmpty()) {
            Text(
                text = "Found ${foundNodes.size} nodes nearby",
                color = Primary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        NetworkRadar(foundNodes.size)
    }
}

@Composable
fun BluetoothDisabledUI(onEnable: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black).padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Bluetooth Required", color = Color.White, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Please enable Bluetooth to join the offline network.", color = Color.Gray, textAlign = TextAlign.Center)
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onEnable, modifier = Modifier.fillMaxWidth().height(56.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary), shape = RoundedCornerShape(28.dp)) {
            Text("Enable Bluetooth", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatusLayout(
    title: String,
    nodeId: String,
    mode: String,
    foundNodes: List<BleNode>,
    onContinue: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.Black).padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(60.dp))
        Text(text = title, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // عرض قائمة الأجهزة المكتشفة
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            if (foundNodes.isEmpty()) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.align(Alignment.Center)) {
                    NetworkRadar(0)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("No other nodes found yet", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { Text("Active Nodes Nearby:", color = Color.Gray, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp)) }
                    items(foundNodes) { node ->
                        NodeItem(node)
                    }
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFF1B3B5A), RoundedCornerShape(16.dp)).padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusRow("Your Device ID", nodeId.take(8))
                StatusRow("Network Mode", mode)
                StatusRow("Peers Connected", foundNodes.size.toString())
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().height(60.dp), shape = RoundedCornerShape(20.dp), colors = ButtonDefaults.buttonColors(containerColor = Primary)) {
            Text(text = "Enter Network", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        }
        Spacer(modifier = Modifier.height(40.dp))
    }
}

@Composable
fun NodeItem(node: BleNode) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0E14), RoundedCornerShape(12.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(8.dp).background(Color(0xFF4CAF50), CircleShape))
        Spacer(modifier = Modifier.width(12.dp))
        Text(text = "Node: ${node.address.take(8)}", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(text = "${node.rssi} dBm", color = Color.Gray, fontSize = 12.sp)
    }
}

@Composable
private fun StatusRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, color = Color.Gray, fontSize = 14.sp)
        Text(text = value, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun NetworkRadar(nodeCount: Int) {
    Box(modifier = Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        repeat(4) { i ->
            Box(modifier = Modifier.size((200 - i * 40).dp).border(1.dp, Color(0xFF0D253F).copy(alpha = 1f - i*0.2f), CircleShape))
        }
        Box(modifier = Modifier.size(12.dp).background(Primary, CircleShape))
        
        // محاكاة وجود نودز على الرادار
        if (nodeCount > 0) {
            Box(modifier = Modifier.size(8.dp).offset(x = 40.dp, y = (-30).dp).background(Color(0xFF4CAF50), CircleShape))
            if (nodeCount > 1) {
                Box(modifier = Modifier.size(8.dp).offset(x = (-50).dp, y = 20.dp).background(Color(0xFF4CAF50), CircleShape))
            }
        }
    }
}
