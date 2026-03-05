package com.jashanpreet.nexmeet.voice

import android.Manifest
import android.media.MediaRecorder
import android.os.CountDownTimer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.core.app.ActivityCompat
import java.io.File

@Composable
fun VoiceRecorderScreen(
    onRecordingComplete: (ByteArray) -> Unit
) {
    val context = LocalContext.current
    var isRecording by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableStateOf(10) }
    var recorder: MediaRecorder? by remember { mutableStateOf(null) }
    var audioFile: File? by remember { mutableStateOf(null) }

    // Use mutableStateOf for stopRecording lambda
    var stopRecordingLambda by remember { mutableStateOf({}) }

    fun stopRecording() {
        recorder?.apply {
            stop()
            release()
        }
        isRecording = false
        val bytes = audioFile?.readBytes() ?: ByteArray(0)
        onRecordingComplete(bytes)
    }

    fun startRecording() {
        ActivityCompat.requestPermissions(
            context as android.app.Activity,
            arrayOf(Manifest.permission.RECORD_AUDIO),
            0
        )
        audioFile = File(context.cacheDir, "voice_sample.3gp")
        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(audioFile!!.absolutePath)
            prepare()
            start()
        }
        isRecording = true
        stopRecordingLambda = { stopRecording() }
        object : CountDownTimer(10000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                timeLeft = (millisUntilFinished / 1000).toInt()
            }
            override fun onFinish() {
                stopRecordingLambda()
            }
        }.start()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F9FF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            "Record Your Voice",
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Tap to record a 10-second sample",
            style = TextStyle(fontSize = 16.sp, color = Color(0xFF6B7280))
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = { if (!isRecording) startRecording() },
            enabled = !isRecording,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(0.7f).height(56.dp)
        ) {
            Text(if (isRecording) "Recording..." else "Start Recording")
        }
        if (isRecording) {
            Spacer(modifier = Modifier.height(24.dp))
            Text("Time left: $timeLeft s", style = TextStyle(fontSize = 18.sp, color = Color(0xFF2563EB)))
        }
    }
}
