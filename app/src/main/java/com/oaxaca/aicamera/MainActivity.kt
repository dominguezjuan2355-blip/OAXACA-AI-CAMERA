package com.oaxaca.aicamera

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { CameraHome() } }
    }
}

private val Ink = Color(0xFF090A0D)
private val Glass = Color(0x36FFFFFF)
private val Edge = Color(0x55FFFFFF)

@Composable
fun CameraHome() {
    val context = LocalContext.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { hasPermission = it }

    LaunchedEffect(Unit) { if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA) }\n\n    var captureSignal by remember { mutableIntStateOf(0) }\n\n    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().background(
                Brush.radialGradient(listOf(Color(0xFF343943), Ink), radius = 950f)
            ))
            Column(
                modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("OAXACA", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("AI CAMERA", color = Color.LightGray, fontSize = 11.sp, letterSpacing = 4.sp)
                    }
                    GlassIcon { Icon(Icons.Default.Settings, null, tint = Color.White) }
                }
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFF171A20))
                        .border(1.dp, Edge, RoundedCornerShape(34.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (hasPermission) {
                        CameraPreview(Modifier.fillMaxSize(), captureSignal)
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.PhotoCamera, null, tint = Color(0xFFBFC5D0), modifier = Modifier.size(48.dp))
                            Spacer(Modifier.height(12.dp))
                            Text("PERMISO DE CÁMARA", color = Color.White, fontWeight = FontWeight.SemiBold)
                            Text("Actívalo para iniciar la cámara", color = Color.LightGray, fontSize = 12.sp)
                            Spacer(Modifier.height(14.dp))
                            GlassPill("SOLICITANDO PERMISO")
                        }
                    }
                    Row(Modifier.align(Alignment.TopCenter).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassPill("LIVE PHOTO · PRÓXIMAMENTE")
                        Spacer(Modifier.weight(1f))
                        GlassPill("IA AUTO")
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    GlassIcon { Icon(Icons.Default.Collections, null, tint = Color.White) }
                    Box(
                        Modifier.size(76.dp).background(Color.White, CircleShape).padding(5.dp)
                            .border(2.dp, Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(Modifier.fillMaxSize().background(Color.White, CircleShape))
                    }
                    GlassIcon { Icon(Icons.Default.FlipCameraAndroid, null, tint = Color.White) }
                }
                Spacer(Modifier.height(18.dp))
                Text("FOTO     VIDEO     LIVE PHOTO", color = Color(0xFFD9DCE2), fontSize = 11.sp, letterSpacing = 1.5.sp)
                Spacer(Modifier.height(12.dp))
                Text("Captura. Mejora. Comparte.", color = Color(0xFF9298A4), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun CameraPreview(modifier: Modifier = Modifier, captureSignal: Int) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }

    LaunchedEffect(captureSignal, imageCapture) {\n        val capture = imageCapture\n        if (captureSignal > 0 && capture != null) {\n            val values = ContentValues().apply {\n                put(MediaStore.MediaColumns.DISPLAY_NAME, "OAXACA_\u0024{System.currentTimeMillis()}.jpg")\n                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")\n            }\n            val output = ImageCapture.OutputFileOptions.Builder(\n                context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values\n            ).build()\n            capture.takePicture(output, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {\n                override fun onImageSaved(result: ImageCapture.OutputFileResults) { }\n                override fun onError(exception: ImageCaptureException) { }\n            })\n        }\n    }\n\n    DisposableEffect(lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        val listener = Runnable {
            val cameraProvider = cameraProviderFuture.get()
            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }
            val capture = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    capture
                )
                imageCapture = capture
            } catch (_: Exception) {
                imageCapture = null
            }
        }
        cameraProviderFuture.addListener(listener, ContextCompat.getMainExecutor(context))
        onDispose {
            imageCapture = null
            if (cameraProviderFuture.isDone) {
                runCatching { cameraProviderFuture.get().unbindAll() }
            }
        }
    }

    Box(modifier) {
        AndroidView(
            factory = { previewView },
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun GlassIcon(content: @Composable () -> Unit) {
    Box(Modifier.size(48.dp).background(Glass, CircleShape).border(1.dp, Edge, CircleShape), contentAlignment = Alignment.Center) {
        content()
    }
}

@Composable
private fun GlassPill(label: String) {
    Box(Modifier.background(Glass, RoundedCornerShape(50)).border(1.dp, Edge, RoundedCornerShape(50)).padding(horizontal = 13.dp, vertical = 8.dp)) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
    }
}
