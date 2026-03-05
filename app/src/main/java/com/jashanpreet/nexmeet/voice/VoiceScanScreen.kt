package com.jashanpreet.nexmeet.voice

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashanpreet.nexmeet.VoiceEmotionDetector
import com.jashanpreet.nexmeet.model.VoiceProfile
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun VoiceScanScreen(onProfileCreated: (VoiceProfile) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isRecording by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(10) }
    var scanStatus by remember { mutableStateOf("Tap to start 10s voice scan") }
    
    val recorder = remember { VoiceRecorder(context) }
    val detector = remember { VoiceEmotionDetector(context) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isRecording = true
            recorder.startRecording()
        } else {
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = ""
    )

    LaunchedEffect(isRecording) {
        if (isRecording) {
            timeLeft = 10
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            isRecording = false
            recorder.stopRecording()
            scanStatus = "Analyzing your personality..."
            delay(1500)
            val profile = detector.analyzeVoiceCharacteristics(
                recorder.getMockFrequencies(),
                recorder.getMockEnergy(),
                recorder.getMockFrequencies()
            )
            onProfileCreated(profile)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAFAFA)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Voice Scan", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("We'll analyze your pitch, energy, and tone.", color = Color.Gray)

        Spacer(modifier = Modifier.height(60.dp))

        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier.size(150.dp * scale).clip(CircleShape).background(Color(0xFF6366F1).copy(alpha = 0.2f))
            )
            FloatingActionButton(
                onClick = { 
                    if (!isRecording) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                containerColor = if (isRecording) Color.Red else Color(0xFF6366F1)
            ) {
                if (isRecording) {
                    Text("$timeLeft", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.Mic, contentDescription = "Record", tint = Color.White, modifier = Modifier.size(40.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Text(scanStatus, fontWeight = FontWeight.SemiBold, color = Color.DarkGray)

        Spacer(modifier = Modifier.height(100.dp))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Cancel")
        }
    }
}
