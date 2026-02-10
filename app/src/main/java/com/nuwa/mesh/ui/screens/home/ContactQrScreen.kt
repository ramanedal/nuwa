/**
 * ملف: ContactQrScreen.kt
 * الوظيفة: تبادل الهويات عبر الـ QR مع إرسال حزمة تعارف تلقائية للطرف الآخر.
 */
package com.nuwa.mesh.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.gson.Gson
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import com.nuwa.mesh.core.network.NetworkService
import com.nuwa.mesh.data.IdentityDataStore
import com.nuwa.mesh.data.contacts.ContactsStore
import com.nuwa.mesh.data.contacts.KnownContact
import kotlinx.coroutines.launch
import java.util.concurrent.Executors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactQrScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val identityStore = remember { IdentityDataStore(context) }
    val contactsStore = remember { ContactsStore(context) }
    
    val identity by identityStore.identityFlow.collectAsState(initial = null)
    val contacts by contactsStore.contactsFlow.collectAsState(initial = emptyList())

    var showScanner by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) showScanner = true else scope.launch { snackbarHostState.showSnackbar("Camera permission required") }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }, containerColor = Color.Black) { padding ->
        var selectedTab by remember { mutableIntStateOf(0) }
        val tabs = listOf("My QR", "Contacts")

        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Contacts & Identity", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(20.dp))
            TabRow(selectedTabIndex = selectedTab, containerColor = Color.Transparent, contentColor = Color.White, indicator = { tabPositions -> TabRowDefaults.SecondaryIndicator(Modifier.tabIndicatorOffset(tabPositions[selectedTab]), color = Color(0xFF00B0FF)) }) {
                tabs.forEachIndexed { index, title -> Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title, fontWeight = FontWeight.Bold) }) }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                when (selectedTab) {
                    0 -> MyQrTab(identity)
                    1 -> ContactsTab(contacts)
                }
            }
            if (selectedTab == 1) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) showScanner = true else cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth().height(60.dp), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00B0FF)), shape = RoundedCornerShape(20.dp)) {
                    Icon(Icons.Default.Add, contentDescription = null); Spacer(modifier = Modifier.width(8.dp)); Text("Add Contact (Scan QR)", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showScanner) {
        QrScannerDialog(
            onScan = { qrText ->
                try {
                    val remoteData = Gson().fromJson(qrText, QrIdentity::class.java)
                    scope.launch {
                        // 1. حفظ جهة الاتصال محلياً
                        contactsStore.save(KnownContact(remoteData.nodeId, remoteData.name))

                        // 2. إرسال "حزمة تعارف" للطرف الآخر لكي يضيفك هو أيضاً تلقائياً
                        identity?.let { myId ->
                            val introMessage = "INTRO_MSG:${myId.displayName}:${myId.nodeId}"
                            NetworkService.getInstance().sendMessage(introMessage)
                        }

                        showScanner = false
                        snackbarHostState.showSnackbar("Added ${remoteData.name}")
                    }
                } catch (e: Exception) { Log.e("QR-SCAN", "Invalid QR") }
            },
            onDismiss = { showScanner = false }
        )
    }
}

@Composable
fun MyQrTab(identity: com.nuwa.mesh.data.Identity?) {
    Column(modifier = Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        identity?.let { id ->
            Text(id.displayName, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
            Text("Node ID: ${id.nodeId.take(12)}...", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(40.dp))
            val qrBitmap = remember(id) { generateQrCode(Gson().toJson(QrIdentity(id.nodeId, id.displayName))) }
            qrBitmap?.let {
                Box(modifier = Modifier.size(280.dp).background(Color.White, RoundedCornerShape(24.dp)).padding(16.dp), contentAlignment = Alignment.Center) {
                    Image(bitmap = it.asImageBitmap(), contentDescription = "My QR", modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
fun ContactsTab(contacts: List<KnownContact>) {
    if (contacts.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("No contacts added yet.", color = Color.Gray) }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(contacts) { contact ->
                Row(modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0E14), RoundedCornerShape(16.dp)).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(45.dp).background(Color.White.copy(0.1f), CircleShape), contentAlignment = Alignment.Center) { Icon(Icons.Default.Person, contentDescription = null, tint = Color.White) }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(contact.name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text("ID: ${contact.nodeId.take(8)}...", color = Color.Gray, fontSize = 12.sp)
                    }
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4CAF50))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScannerDialog(onScan: (String) -> Unit, onDismiss: () -> Unit) {
    BasicAlertDialog(onDismissRequest = onDismiss, properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false), modifier = Modifier.fillMaxSize(),
        content = {
            Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
                AndroidScanner(onScan)
                IconButton(onClick = onDismiss, modifier = Modifier.align(Alignment.TopStart).padding(24.dp).background(Color.Black.copy(0.5f), CircleShape)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White) }
                Box(modifier = Modifier.size(250.dp).border(2.dp, Color.White, RoundedCornerShape(24.dp)).align(Alignment.Center))
                Text("Center the QR code inside the frame", color = Color.White, modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 80.dp))
            }
        }
    )
}

@androidx.annotation.OptIn(androidx.camera.core.ExperimentalGetImage::class)
@Composable
fun AndroidScanner(onScan: (String) -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    AndroidView(factory = { ctx ->
        val previewView = PreviewView(ctx)
        val executor = Executors.newSingleThreadExecutor()
        cameraProviderFuture.addListener({
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            val barcodeScanner = BarcodeScanning.getClient()
            val imageAnalysis = ImageAnalysis.Builder().setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST).build()
            imageAnalysis.setAnalyzer(executor) { imageProxy ->
                val mediaImage = imageProxy.image
                if (mediaImage != null) {
                    val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                    barcodeScanner.process(image).addOnSuccessListener { barcodes ->
                        for (barcode in barcodes) { barcode.rawValue?.let { onScan(it) } }
                    }.addOnCompleteListener { imageProxy.close() }
                } else imageProxy.close()
            }
            val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA
            try { cameraProvider.unbindAll(); cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis) } catch (e: Exception) { Log.e("Scanner", "Binding failed", e) }
        }, ContextCompat.getMainExecutor(ctx))
        previewView
    }, modifier = Modifier.fillMaxSize())
}

data class QrIdentity(val nodeId: String, val name: String)

private fun generateQrCode(text: String): Bitmap? {
    return try {
        val bitMatrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 512, 512)
        val bitmap = Bitmap.createBitmap(512, 512, Bitmap.Config.RGB_565)
        for (x in 0 until 512) { for (y in 0 until 512) { bitmap.setPixel(x, y, if (bitMatrix[x, y]) android.graphics.Color.BLACK else android.graphics.Color.WHITE) } }
        bitmap
    } catch (e: Exception) { null }
}
