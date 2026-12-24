package com.oaxaca.aicamera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.HdrAuto
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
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
                Spacer(Modifier.height(24.dp))
                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .background(Color(0xFF171A20), RoundedCornerShape(34.dp))
                        .border(1.dp, Edge, RoundedCornerShape(34.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.PhotoCamera, null, tint = Color(0xFFBFC5D0), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(12.dp))
                        Text("TU CÁMARA", color = Color.White, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                        Text("Vista previa en preparación", color = Color.LightGray, fontSize = 12.sp)
                    }
                    Row(Modifier.align(Alignment.TopCenter).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        GlassPill("LIVE PHOTO")
                        Spacer(Modifier.weight(1f))
                        GlassPill("IA AUTO")
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    GlassIcon { Icon(Icons.Default.Collections, null, tint = Color.White) }
                    Box(Modifier.size(76.dp).background(Color.White, CircleShape).padding(5.dp).border(2.dp, Color.Black, CircleShape), contentAlignment = Alignment.Center) {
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
private fun GlassIcon(content: @Composable () -> Unit) {
    Box(Modifier.size(48.dp).background(Glass, CircleShape).border(1.dp, Edge, CircleShape), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun GlassPill(label: String) {
    Box(Modifier.background(Glass, RoundedCornerShape(50)).border(1.dp, Edge, RoundedCornerShape(50)).padding(horizontal = 13.dp, vertical = 8.dp)) {
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium, letterSpacing = 1.sp)
    }
}
