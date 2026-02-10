package com.nuwa.mesh.ui.screens.premissions

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.nuwa.mesh.R
import com.nuwa.mesh.ui.theme.*

private data class PermissionDetails(val title: String, val rationale: String)

@Composable
fun PermissionsScreen(
    onContinue: () -> Unit,
    onLimited: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    BackHandler {
        onBack()
    }

    fun arePermissionsGranted(perms: Array<String>): Boolean {
        return perms.all { 
            ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED 
        }
    }

    val bluetoothGroup = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_ADVERTISE)
    } else {
        arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    val storageGroup = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf() 
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

    val cameraGroup = arrayOf(Manifest.permission.CAMERA)

    var bluetoothEnabled by remember { mutableStateOf(arePermissionsGranted(bluetoothGroup)) }
    var storageEnabled by remember { mutableStateOf(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) true else arePermissionsGranted(storageGroup)) }
    var cameraEnabled by remember { mutableStateOf(arePermissionsGranted(cameraGroup)) }
    var batteryEnabled by remember { mutableStateOf(false) }

    var pendingType by remember { mutableStateOf<String?>(null) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var dialogDetails by remember { mutableStateOf<PermissionDetails?>(null) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val allGranted = result.values.all { it }
        val type = pendingType ?: return@rememberLauncherForActivityResult
        
        when (type) {
            "bluetooth" -> bluetoothEnabled = allGranted
            "storage" -> storageEnabled = allGranted
            "camera" -> cameraEnabled = allGranted
        }

        if (!allGranted) {
            val permToCheck = result.keys.firstOrNull()
            if (permToCheck != null && activity != null && !ActivityCompat.shouldShowRequestPermissionRationale(activity, permToCheck)) {
                dialogDetails = getDetailsForType(type)
                showSettingsDialog = true
            }
        }
        pendingType = null
    }

    // المتابعة تتطلب البلوتوث والتخزين والكاميرا
    val allRequiredGranted = bluetoothEnabled && storageEnabled && cameraEnabled

    Column(modifier = Modifier.fillMaxSize().background(color = NuwaDark)) {
        Box(
            modifier = Modifier.fillMaxWidth().background(Bluem, shape = RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp)).padding(top = 48.dp, bottom = 24.dp, start = 16.dp, end = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(id = R.drawable.ic_back), contentDescription = "Back", tint = NuwaWhite, modifier = Modifier.clickable { onBack() })
                Spacer(modifier = Modifier.width(16.dp))
                Text(text = "Prepare Your Device", style = MaterialTheme.typography.titleLarge, color = NuwaWhite)
            }
        }

        Column(modifier = Modifier.weight(1f).padding(20.dp).verticalScroll(rememberScrollState())) {
            PermissionCard(
                title = "Bluetooth & Nearby Devices",
                description = "Used to discover nearby NUWA nodes.",
                iconId = R.drawable.ic_bluetooth,
                status = "REQUIRED",
                isChecked = bluetoothEnabled,
                onCheckedChange = { checked ->
                    if (checked && !bluetoothEnabled) {
                        pendingType = "bluetooth"
                        launcher.launch(bluetoothGroup)
                    }
                }
            )

            PermissionCard(
                title = "Camera Access",
                description = "Required to scan QR codes and add contacts.",
                iconId = R.drawable.ic_wifi, // يمكنك تغيير الأيقونة لاحقاً
                status = "REQUIRED",
                isChecked = cameraEnabled,
                onCheckedChange = { checked ->
                    if (checked && !cameraEnabled) {
                        pendingType = "camera"
                        launcher.launch(cameraGroup)
                    }
                }
            )

            PermissionCard(
                title = "Local Storage",
                description = "Stores messages safely on your device.",
                iconId = R.drawable.ic_storage,
                status = "REQUIRED",
                isChecked = storageEnabled,
                onCheckedChange = { checked ->
                    if (checked && !storageEnabled) {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                            pendingType = "storage"
                            launcher.launch(storageGroup)
                        }
                    }
                }
            )

            PermissionCard(
                title = "Background Activity",
                description = "Improves reliability when screen is off.",
                iconId = R.drawable.ic_battery,
                status = "OPTIONAL",
                isChecked = batteryEnabled,
                onCheckedChange = { batteryEnabled = it }
            )
        }

        Column(modifier = Modifier.padding(20.dp)) {
            Button(
                onClick = onContinue,
                enabled = allRequiredGranted,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Primary, disabledContainerColor = DarkBlue),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text(text = "Enable & Continue", style = MaterialTheme.typography.titleMedium, color = if (allRequiredGranted) Color.White else Color.Gray)
            }

            TextButton(onClick = onLimited, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 8.dp)) {
                Text(text = "Continue with Limited Mode", style = MaterialTheme.typography.labelSmall, color = Primary)
            }
        }
    }
}

private fun getDetailsForType(type: String): PermissionDetails {
    return when (type) {
        "bluetooth" -> PermissionDetails("Bluetooth Group", "All Bluetooth permissions are required for mesh networking.")
        "storage" -> PermissionDetails("Storage", "Storage access is needed for messages.")
        "camera" -> PermissionDetails("Camera", "Camera access is required to scan QR codes.")
        else -> PermissionDetails("Permission Required", "Please grant permissions in settings.")
    }
}

@Composable
private fun PermissionRationaleDialog(permissionDetails: PermissionDetails, onDismiss: () -> Unit, onGoToSettings: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(permissionDetails.title, color = Color.White) },
        text = { Text(permissionDetails.rationale, color = Color.LightGray) },
        confirmButton = { Button(onClick = onGoToSettings) { Text("Go to Settings") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Primary) } },
        containerColor = DarkBlue
    )
}

@Composable
private fun PermissionCard(title: String, description: String, iconId: Int, status: String, isChecked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp).clickable { onCheckedChange(!isChecked) }.border(width = if (isChecked) 1.dp else 0.dp, color = if (isChecked) Color.White else Color.Transparent, shape = RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = DarkBlue)
    ) {
        Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(painter = painterResource(id = iconId), contentDescription = null, tint = if (isChecked) Color(0xFF8ECAE6) else Color.White, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.labelLarge, color = Color.White)
                Text(text = description, style = MaterialTheme.typography.labelSmall, color = Color.LightGray)
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(color = Color(0xFF2C3E50), shape = RoundedCornerShape(4.dp)) {
                    Text(text = status, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp), style = TextStyle(fontSize = 8.sp, fontWeight = FontWeight.Bold), color = if (status == "REQUIRED") Color(0xFF8ECAE6) else Color.Gray)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Switch(
                    checked = isChecked, 
                    onCheckedChange = onCheckedChange, 
                    modifier = Modifier.scale(0.8f), 
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White, 
                        checkedTrackColor = Primary, 
                        uncheckedThumbColor = Color.Gray, 
                        uncheckedTrackColor = Color(0xFF2C3E50)
                    ),
                    enabled = !isChecked
                )
            }
        }
    }
}
