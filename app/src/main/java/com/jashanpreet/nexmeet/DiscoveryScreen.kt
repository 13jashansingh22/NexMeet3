package com.jashanpreet.nexmeet

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.*

data class DiscoveryItem(val id: Int, val title: String, val category: String, val color: Color)

@Composable
fun DiscoveryScreen(onBack: () -> Unit, onReelsClick: () -> Unit) {
    val context = LocalContext.current
    var isListening by remember { mutableStateOf(false) }
    var recognizedText by remember { mutableStateOf("Listening for nature or voice...") }
    var discoveredItems by remember { mutableStateOf(listOf<DiscoveryItem>()) }

    val speechRecognizer = remember { SpeechRecognizer.createSpeechRecognizer(context) }
    val speechRecognizerIntent = remember {
        Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            isListening = true
            speechRecognizer.startListening(speechRecognizerIntent)
        } else {
            Toast.makeText(context, "Permission Denied", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(Unit) {
        val listener = object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() { isListening = false }
            override fun onError(error: Int) { isListening = false }
            override fun onResults(results: Bundle?) {
                val data = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                recognizedText = data?.get(0) ?: "Could not detect"
                updateDiscoveryItems(recognizedText) { items ->
                    discoveredItems = items
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        speechRecognizer.setRecognitionListener(listener)
        onDispose { speechRecognizer.destroy() }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isListening) 1.2f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { onBack() },
                    tint = Color(0xFF6366F1)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    "AI Discovery",
                    style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold)
                )
            }
            
            IconButton(onClick = onReelsClick) {
                Icon(Icons.Default.PlayCircle, contentDescription = "Reels", tint = Color(0xFF6366F1), modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(40.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp * scale)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0xFF6366F1).copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
            )

            FloatingActionButton(
                onClick = {
                    if (!isListening) {
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        speechRecognizer.stopListening()
                        isListening = false
                    }
                },
                containerColor = if (isListening) Color.Red else Color(0xFF6366F1),
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.size(80.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = "Listen", modifier = Modifier.size(40.dp))
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = if (isListening) "Listening..." else recognizedText,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            style = TextStyle(fontSize = 16.sp, color = Color.Gray)
        )

        Spacer(modifier = Modifier.height(30.dp))

        if (discoveredItems.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Suggested for you",
                    style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold)
                )
                TextButton(onClick = onReelsClick) {
                    Text("View All Reels", color = Color(0xFF6366F1))
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(discoveredItems) { item ->
                    DiscoveryCard(item, onReelsClick)
                }
            }
        }
    }
}

@Composable
fun DiscoveryCard(item: DiscoveryItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(item.color)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(item.title, style = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp))
                Text(item.category, style = TextStyle(color = Color.Gray, fontSize = 12.sp))
            }
        }
    }
}

fun updateDiscoveryItems(text: String, onUpdate: (List<DiscoveryItem>) -> Unit) {
    val items = mutableListOf<DiscoveryItem>()
    val lower = text.lowercase()
    
    if (lower.contains("nature") || lower.contains("tree") || lower.contains("bird") || lower.contains("rain")) {
        items.add(DiscoveryItem(1, "Nature Walk Reels", "Nature", Color(0xFF4CAF50)))
        items.add(DiscoveryItem(2, "Peaceful Forest Sounds", "Nature", Color(0xFF8BC34A)))
    } else if (lower.contains("music") || lower.contains("song") || lower.contains("dance")) {
        items.add(DiscoveryItem(3, "Top Dance Challenges", "Entertainment", Color(0xFFFF4081)))
        items.add(DiscoveryItem(4, "Trending Beats 2024", "Music", Color(0xFFE91E63)))
    } else {
        items.add(DiscoveryItem(5, "General Trending Reels", "Trending", Color(0xFF6366F1)))
        items.add(DiscoveryItem(6, "NexMeet Community Highlights", "Community", Color(0xFF3F51B5)))
    }
    onUpdate(items)
}
