package com.nuwa.mesh.ui.screens.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nuwa.mesh.R
import com.nuwa.mesh.core.network.models.MeshMessage
import com.nuwa.mesh.data.NetworkMode
import com.nuwa.mesh.data.mesh.NodeRegistry
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    onNavigateToQr: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val networkMode by viewModel.networkMode.collectAsState()
    val aliveNodes by remember { mutableStateOf(NodeRegistry.getAliveNodes()) }
    
    var showMessageTypes by remember { mutableStateOf(false) }
    var showCompose by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("Normal") }

    val scope = rememberCoroutineScope()

    BackHandler(enabled = showMessageTypes || showCompose) {
        if (showCompose) showCompose = false else if (showMessageTypes) showMessageTypes = false
    }

    val backgroundBlack = Color(0xFF000000)
    val cardDark = Color(0xFF0A0E14)
    val statusGreen = Color(0xFF4CAF50)
    val statusOrange = Color(0xFFFF9800)
    val sosRed = Color(0xFFE53935)

    Box(modifier = Modifier.fillMaxSize().background(backgroundBlack)) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
            Spacer(modifier = Modifier.height(50.dp))
            // Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("NUWA", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp), color = Color.White)
                Spacer(modifier = Modifier.width(10.dp))
                Image(painter = painterResource(id = R.drawable.nuwa_logo), contentDescription = null, modifier = Modifier.size(40.dp))
            }
            Spacer(modifier = Modifier.height(30.dp))

            StatusPill(networkMode, aliveNodes.size, statusGreen, statusOrange, cardDark, { 
                if (networkMode == NetworkMode.LIMITED) onNavigateToPermissions() else viewModel.toggleNetworkMode()
            }, onNavigateToQr)

            Spacer(modifier = Modifier.height(40.dp))
            Text("Message Threads", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Spacer(modifier = Modifier.height(20.dp))

            if (messages.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("No messages yet", color = Color.Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(messages.reversed()) { msg ->
                        ThreadItem(msg, if (msg.payload.contains("SOS")) sosRed else statusGreen, cardDark)
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                Button(onClick = { showMessageTypes = true }, colors = ButtonDefaults.buttonColors(containerColor = cardDark), shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.height(50.dp).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp))) {
                    Icon(Icons.Default.Email, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("New Message", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // --- SOS Button with Auto-Trigger after 3s ---
            var isHolding by remember { mutableStateOf(false) }
            var sosProgress by remember { mutableStateOf(0f) }
            val animatedProgress by animateFloatAsState(targetValue = sosProgress, label = "SOS Progress")
            
            LaunchedEffect(isHolding) {
                if (isHolding) {
                    val startTime = System.currentTimeMillis()
                    while (isHolding && sosProgress < 1f) {
                        val elapsed = System.currentTimeMillis() - startTime
                        sosProgress = (elapsed / 3000f).coerceAtMost(1f)
                        if (sosProgress >= 1f) {
                            viewModel.triggerSos()
                            isHolding = false // Stop holding after trigger
                        }
                        delay(16)
                    }
                } else {
                    sosProgress = 0f
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .padding(bottom = 10.dp)
                    .background(sosRed.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isHolding = true
                                try { awaitRelease() } finally { isHolding = false }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress },
                    modifier = Modifier.fillMaxSize(),
                    color = sosRed,
                    trackColor = Color.Transparent,
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                Text(
                    text = if (sosProgress > 0 && sosProgress < 1f) "HOLDING..." else if (sosProgress >= 1f) "SOS SENT!" else "HOLD FOR SOS",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        AnimatedVisibility(visible = showMessageTypes, enter = fadeIn(), exit = fadeOut()) {
            MessageTypeSelectionOverlay(onSelect = { type -> selectedType = type; showMessageTypes = false; showCompose = true }, onDismiss = { showMessageTypes = false })
        }
        AnimatedVisibility(visible = showCompose, enter = fadeIn(), exit = fadeOut()) {
            ComposeMessageOverlay(selectedType, onSend = { text -> if (selectedType == "SOS") viewModel.triggerSos() else viewModel.sendMessage(text); showCompose = false }, onDismiss = { showCompose = false })
        }
    }
}

@Composable
fun StatusPill(networkMode: NetworkMode, nodeCount: Int, statusGreen: Color, statusOrange: Color, cardDark: Color, onModeToggle: () -> Unit, onContactClick: () -> Unit) {
    val isFullMode = networkMode == NetworkMode.FULL
    val statusText = if (isFullMode) "Full Mode Active" else "Limited Mode"
    val statusColor = if (isFullMode) statusGreen else statusOrange
    Row(modifier = Modifier.fillMaxWidth().height(56.dp).background(cardDark, RoundedCornerShape(16.dp)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onModeToggle() }.padding(vertical = 4.dp)) {
            Box(modifier = Modifier.size(12.dp).background(statusColor, CircleShape))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(text = statusText, color = statusColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                if (nodeCount > 0) Text(text = "$nodeCount nodes nearby", color = Color.Gray, fontSize = 11.sp)
            }
        }
        IconButton(onClick = onContactClick) { Icon(Icons.Default.Person, contentDescription = "My QR", tint = Color.White) }
    }
}

@Composable
fun ThreadItem(message: MeshMessage, statusGreen: Color, cardDark: Color) {
    val time = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))
    val isSos = message.payload.contains("SOS")
    Row(modifier = Modifier.fillMaxWidth().height(85.dp).background(cardDark, RoundedCornerShape(18.dp)).border(1.dp, if (isSos) Color.Red.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f), RoundedCornerShape(18.dp)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(50.dp).background(if (isSos) Color.Red.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f), CircleShape), contentAlignment = Alignment.Center) {
            Box(modifier = Modifier.size(10.dp).align(Alignment.BottomEnd).background(statusGreen, CircleShape).border(2.dp, cardDark, CircleShape))
            if (isSos) Icon(Icons.Default.Notifications, contentDescription = null, tint = Color.Red, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = message.payload.take(25) + if (message.payload.length > 25) ".." else "", color = if (isSos) Color.Red else Color.White, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = "From: ${message.senderNodeId.take(8)} • $time", color = Color.Gray, fontSize = 13.sp)
        }
        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = statusGreen, modifier = Modifier.size(24.dp))
    }
}

@Composable
fun MessageTypeSelectionOverlay(onSelect: (String) -> Unit, onDismiss: () -> Unit) {
    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.9f)).clickable { onDismiss() }) {
        Column(modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color(0xFF0A0E14), RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)).padding(24.dp).clickable(enabled = false) {}) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("What are you sending?", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = null, tint = Color.White) }
            }
            Spacer(modifier = Modifier.height(24.dp))
            TypeOption(Icons.Default.Email, "Normal Message", "Delivered when possible", Color.White) { onSelect("Normal") }
            TypeOption(Icons.Default.Warning, "Urgent Message", "Needs priority delivery", Color(0xFFFFC107)) { onSelect("Urgent") }
            TypeOption(Icons.Default.Notifications, "SOS / Emergency", "Broadcast life signal", Color(0xFFE53935)) { onSelect("SOS") }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun TypeOption(icon: ImageVector, title: String, sub: String, iconColor: Color, onClick: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp).background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp)).clickable { onClick() }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = iconColor, modifier = Modifier.size(28.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold); Text(sub, color = Color.Gray, fontSize = 12.sp)
        }
        Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun ComposeMessageOverlay(type: String, onSend: (String) -> Unit, onDismiss: () -> Unit) {
    var text by remember { mutableStateOf("") }
    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "$type Message", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White) }
            }
            Spacer(modifier = Modifier.height(40.dp))
            OutlinedTextField(value = text, onValueChange = { text = it }, modifier = Modifier.fillMaxWidth().height(200.dp), placeholder = { Text("Write your message...", color = Color.Gray) },
                colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF0A0E14), unfocusedContainerColor = Color(0xFF0A0E14), focusedTextColor = Color.White, unfocusedTextColor = Color.White), shape = RoundedCornerShape(16.dp))
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = { if (text.isNotBlank()) onSend(text) }, modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = if (type == "SOS") Color.Red else Color(0xFF4CAF50)), shape = RoundedCornerShape(20.dp)) {
                Text("Send", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }
    }
}
