package com.jashanpreet.nexmeet

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaRecorder
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

/**
 * Screen for testing voice emotion detection
 * Allows users to record voice and see their emotional profile
 */
@Composable
fun VoiceDetectionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var voiceProfile by remember { mutableStateOf<VoiceProfile?>(null) }
    var recordingTime by remember { mutableStateOf(0) }
    var hasPermission by remember { mutableStateOf(false) }

    val primaryColor = Color(0xFF6366F1)
    val textColor = Color(0xFF1F2937)

    LaunchedEffect(Unit) {
        hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
    }

    // Simulate recording timer
    LaunchedEffect(isRecording) {
        if (isRecording) {
            while (isRecording && recordingTime < 30) {
                delay(1000)
                recordingTime++
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                modifier = Modifier
                    .size(24.dp),
                tint = primaryColor
            )

            Text(
                "Voice Detection",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )

            Spacer(modifier = Modifier.width(24.dp))
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Introduction Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F9FF))
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "🎤 Voice Analysis",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1)
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Record your voice to detect your emotional tone and human nature characteristics. This will personalize your feed!",
                    style = TextStyle(
                        fontSize = 12.sp,
                        color = Color(0xFF0C4A6E)
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Recording Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Recording Indicator
                if (isRecording) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = Color(0xFFEF4444),
                                shape = RoundedCornerShape(50.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "$recordingTime\"",
                            style = TextStyle(
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                color = primaryColor,
                                shape = RoundedCornerShape(50.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Mic",
                            modifier = Modifier.size(48.dp),
                            tint = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    if (isRecording) "Recording..." else "Ready to Record",
                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = textColor
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Record Button
                Button(
                    onClick = {
                        isRecording = !isRecording
                        if (!isRecording) {
                            recordingTime = 0
                            // Simulate voice detection
                            simulateVoiceDetection { profile ->
                                voiceProfile = profile
                            }
                        } else {
                            recordingTime = 0
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) Color(0xFFEF4444) else primaryColor
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        if (isRecording) "Stop Recording" else "Start Recording",
                        style = TextStyle(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Results Section
        if (voiceProfile != null) {
            Text(
                "Your Voice Profile",
                style = TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Emotion Card
            VoiceProfileCard(
                title = "Detected Emotion",
                value = voiceProfile!!.voiceEmotion.name,
                color = Color(0xFFFF6B6B),
                percentage = voiceProfile!!.confidenceScore
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Human Nature Card
            VoiceProfileCard(
                title = "Human Nature",
                value = voiceProfile!!.humanNature.name,
                color = Color(0xFF4ECDC4),
                percentage = null
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stats Cards
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    label = "Pitch",
                    value = voiceProfile!!.pitchLevel.toInt(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Energy",
                    value = voiceProfile!!.energyLevel.toInt(),
                    modifier = Modifier.weight(1f)
                )
                StatCard(
                    label = "Speech Rate",
                    value = voiceProfile!!.speakingRate.toInt(),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Matching Content Info
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "✨ Personalized Feed",
                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Your feed will now show content matching your voice profile for better recommendations!",
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = Color(0xFF15803D)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun VoiceProfileCard(
    title: String,
    value: String,
    color: Color,
    percentage: Float?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        title,
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = Color(0xFF6B7280)
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        value.replace("_", " "),
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = color
                        )
                    )
                }

                if (percentage != null) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(color.copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "${percentage.toInt()}%",
                            style = TextStyle(
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "$value",
                style = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF6366F1)
                )
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                label,
                style = TextStyle(
                    fontSize = 10.sp,
                    color = Color(0xFF6B7280)
                )
            )
        }
    }
}

/**
 * Simulate voice detection for demo purposes
 */
private fun simulateVoiceDetection(onProfile: (VoiceProfile) -> Unit) {
    // Simulated voice data
    val pitchData = floatArrayOf(120f, 125f, 130f, 128f, 132f, 135f)
    val energyData = floatArrayOf(0.6f, 0.65f, 0.70f, 0.68f, 0.72f, 0.75f)
    val frequencyData = floatArrayOf(150f, 155f, 160f, 158f, 162f, 165f)

    // Simulate random voice profile
    val profile = VoiceProfile(
        voiceEmotion = VoiceEmotion.HAPPY,
        humanNature = HumanNature.EXTROVERTED,
        pitchLevel = 65f,
        energyLevel = 72f,
        speakingRate = 58f,
        confidenceScore = 85f
    )

    onProfile(profile)
}

