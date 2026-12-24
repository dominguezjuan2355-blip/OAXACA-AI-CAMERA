package com.oaxaca.aicamera

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.os.Bundle
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.MediaStoreOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    var hasCameraPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var hasAudioPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        hasCameraPermission = result[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasAudioPermission = result[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
    }

    var captureSignal by remember { mutableIntStateOf(0) }
    var recordingToggleSignal by remember { mutableIntStateOf(0) }
    var isRecording by remember { mutableStateOf(false) }
    var selectedMode by remember { mutableStateOf("FOTO") }
    var aiStatus by remember { mutableStateOf("Elige una foto para analizarla con IA.") }
    var aiBusy by remember { mutableStateOf(false) }
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            aiBusy = true
            aiStatus = "Analizando imagen…"
            val image = runCatching { InputImage.fromFilePath(context, uri) }.getOrNull()
            if (image == null) {
                aiBusy = false
                aiStatus = "No se pudo abrir esa imagen."
            } else {
                val labeler = ImageLabeling.getClient(ImageLabelerOptions.DEFAULT_OPTIONS)
                labeler.process(image)
                    .addOnSuccessListener { labels ->
                        aiStatus = if (labels.isEmpty()) "No se detectaron elementos con suficiente confianza." else
                            labels.sortedByDescending { it.confidence }.take(5).joinToString(" · ") {
                                "${it.text} (${(it.confidence * 100).toInt()}%)"
                            }
                        aiBusy = false
                        labeler.close()
                    }
                    .addOnFailureListener {
                        aiStatus = "La IA no pudo analizar la foto. Intenta otra vez."
                        aiBusy = false
                        labeler.close()
                    }
            }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Column(
            modifier = Modifier.fillMaxSize()
                .background(Brush.radialGradient(listOf(Color(0xFF343943), Ink), radius = 950f))
                .statusBarsPadding().navigationBarsPadding().padding(20.dp),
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
                Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(34.dp))
                    .background(Color(0xFF171A20)).border(1.dp, Edge, RoundedCornerShape(34.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (hasCameraPermission) {
                    CameraPreview(
                        modifier = Modifier.fillMaxSize(),
                        captureSignal = captureSignal,
                        recordingToggleSignal = recordingToggleSignal,
                        audioEnabled = hasAudioPermission,
                        onRecordingChanged = { isRecording = it }
                    )
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoCamera, null, tint = Color(0xFFBFC5D0), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("PERMISO DE CÁMARA", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("Concede permiso para iniciar", color = Color.LightGray, fontSize = 12.sp)
                    }
                }
                Row(Modifier.align(Alignment.TopCenter).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassPill(if (selectedMode == "VIDEO") "VIDEO HD" else "LIVE PHOTO · EN DESARROLLO")
                    Spacer(Modifier.weight(1f))
                    GlassPill(if (isRecording) "GRABANDO" else "IA AUTO")
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                GlassIcon { Icon(Icons.Default.Collections, null, tint = Color.White) }
                Box(
                    Modifier.size(76.dp).clickable {
                        if (!hasCameraPermission) {
                            permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
                        } else if (selectedMode == "VIDEO") {
                            recordingToggleSignal++
                        } else {
                            captureSignal++
                        }
                    }.background(if (isRecording) Color(0xFFFF4545) else Color.White, CircleShape)
                        .padding(5.dp).border(2.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (isRecording) {
                        Icon(Icons.Default.Stop, contentDescription = "Detener grabación", tint = Color.White, modifier = Modifier.size(34.dp))
                    } else if (selectedMode == "VIDEO") {
                        Icon(Icons.Default.Videocam, contentDescription = "Iniciar video", tint = Color.Black, modifier = Modifier.size(34.dp))
                    } else {
                        Icon(Icons.Default.PhotoCamera, contentDescription = "Tomar foto", tint = Color.Black, modifier = Modifier.size(34.dp))
                    }
                }
                GlassIcon { Icon(Icons.Default.FlipCameraAndroid, null, tint = Color.White) }
            }
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(22.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf("FOTO", "VIDEO", "LIVE PHOTO").forEach { mode ->
                    Text(
                        mode,
                        color = if (selectedMode == mode) Color.White else Color(0xFF858B96),
                        fontSize = 11.sp,
                        fontWeight = if (selectedMode == mode) FontWeight.Bold else FontWeight.Normal,
                        letterSpacing = 1.sp,
                        modifier = Modifier.clickable(enabled = !isRecording) {
                            selectedMode = if (mode == "LIVE PHOTO") "FOTO" else mode
                        }.padding(vertical = 8.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                when {
                    isRecording -> "Grabando video en la galería…"
                    selectedMode == "VIDEO" && !hasAudioPermission -> "Video HD · sin audio"
                    selectedMode == "VIDEO" -> "Toca el botón para iniciar o detener"
                    else -> "Captura. Mejora. Comparte."
                },
                color = Color(0xFF9298A4), fontSize = 12.sp
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = { imagePicker.launch("image/*") }, enabled = !aiBusy) {
                Text(if (aiBusy) "ANALIZANDO…" else "ANALIZAR FOTO CON IA")
            }
            Text(aiStatus, color = Color(0xFFB8BEC8), fontSize = 11.sp)
        }
    }
}

@Composable
private fun CameraPreview(
    modifier: Modifier = Modifier,
    captureSignal: Int,
    recordingToggleSignal: Int,
    audioEnabled: Boolean,
    onRecordingChanged: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember { PreviewView(context) }
    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var videoCapture by remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    var activeRecording by remember { mutableStateOf<Recording?>(null) }

    LaunchedEffect(captureSignal, imageCapture) {
        val capture = imageCapture
        if (captureSignal > 0 && capture != null) {
            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "OAXACA_" + System.currentTimeMillis() + ".jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
            }
            val output = ImageCapture.OutputFileOptions.Builder(
                context.contentResolver, MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values
            ).build()
            capture.takePicture(output, ContextCompat.getMainExecutor(context), object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(result: ImageCapture.OutputFileResults) { }
                override fun onError(exception: ImageCaptureException) { }
            })
        }
    }

    LaunchedEffect(recordingToggleSignal, videoCapture) {
        if (recordingToggleSignal > 0) {
            val currentRecording = activeRecording
            if (currentRecording != null) {
                currentRecording.stop()
                activeRecording = null
            } else {
                val capture = videoCapture
                if (capture != null) {
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, "OAXACA_VIDEO_" + System.currentTimeMillis() + ".mp4")
                        put(MediaStore.MediaColumns.MIME_TYPE, "video/mp4")
                    }
                    val output = MediaStoreOutputOptions.Builder(
                        context.contentResolver, MediaStore.Video.Media.EXTERNAL_CONTENT_URI
                    ).setContentValues(values).build()
                    try {
                        var pending = capture.output.prepareRecording(context, output)
                        if (audioEnabled) pending = pending.withAudioEnabled()
                        activeRecording = pending.start(ContextCompat.getMainExecutor(context)) { event ->
                            when (event) {
                                is VideoRecordEvent.Start -> onRecordingChanged(true)
                                is VideoRecordEvent.Finalize -> {
                                    activeRecording = null
                                    onRecordingChanged(false)
                                }
                            }
                        }
                    } catch (_: SecurityException) {
                        onRecordingChanged(false)
                    } catch (_: IllegalStateException) {
                        onRecordingChanged(false)
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val providerFuture = ProcessCameraProvider.getInstance(context)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
            val photo = ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build()
            val recorder = Recorder.Builder()
                .setQualitySelector(QualitySelector.from(Quality.HD))
                .build()
            val video = VideoCapture.withOutput(recorder)
            try {
                provider.unbindAll()
                provider.bindToLifecycle(lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, photo, video)
                imageCapture = photo
                videoCapture = video
            } catch (_: Exception) {
                imageCapture = null
                videoCapture = null
            }
        }, ContextCompat.getMainExecutor(context))
        onDispose {
            activeRecording?.stop()
            activeRecording = null
            imageCapture = null
            videoCapture = null
            if (providerFuture.isDone) runCatching { providerFuture.get().unbindAll() }
        }
    }

    AndroidView(factory = { previewView }, modifier = modifier)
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
