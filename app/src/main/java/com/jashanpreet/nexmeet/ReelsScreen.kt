package com.jashanpreet.nexmeet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Message
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Reel(
    val id: Int,
    val username: String,
    val description: String,
    val color: Color,
    val emotion: String = "neutral",              // Emotional tone of reel
    val voiceCharacteristic: String = "neutral",  // Voice emotion detected
    val humanNatureTag: String = "balanced",      // Human nature: introverted/extroverted/etc
    val voiceProfileMatch: Float = 0.8f,          // How well it matches user's voice profile
    val hasVoiceOver: Boolean = true              // Whether reel has voice over
)

@Composable
fun ReelsScreen(onBack: () -> Unit) {
    val reels = listOf(
        Reel(
            id = 1,
            username = "@nature_lover",
            description = "Peaceful rain in the forest 🌧️ #nature #peace",
            color = Color(0xFF1E3A8A),
            emotion = "calm",
            voiceCharacteristic = "gentle",
            humanNatureTag = "introverted",
            voiceProfileMatch = 0.85f,
            hasVoiceOver = true
        ),
        Reel(
            id = 2,
            username = "@travel_guru",
            description = "Exploring the hidden gems of the mountains 🏔️",
            color = Color(0xFF065F46),
            emotion = "adventurous",
            voiceCharacteristic = "energetic",
            humanNatureTag = "extroverted",
            voiceProfileMatch = 0.75f,
            hasVoiceOver = true
        ),
        Reel(
            id = 3,
            username = "@tech_wizard",
            description = "New NexMeet AI feature is fire! 🔥 #tech",
            color = Color(0xFF5B21B6),
            emotion = "excited",
            voiceCharacteristic = "enthusiastic",
            humanNatureTag = "creative",
            voiceProfileMatch = 0.80f,
            hasVoiceOver = true
        ),
        Reel(
            id = 4,
            username = "@music_vibes",
            description = "Listening to the sounds of nature... 🎶",
            color = Color(0xFF991B1B),
            emotion = "peaceful",
            voiceCharacteristic = "soft",
            humanNatureTag = "empathetic",
            voiceProfileMatch = 0.82f,
            hasVoiceOver = true
        )
    )

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(reels) { reel ->
                ReelItem(reel)
            }
        }

        // Back Button Overlay
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
                .background(Color.Black.copy(alpha = 0.3f), CircleShape)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
        }
    }
}

@Composable
fun LazyItemScope.ReelItem(reel: Reel) {
    Box(
        modifier = Modifier
            .fillParentMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(reel.color.copy(alpha = 0.8f), Color.Black)
                )
            )
    ) {
        // Voice Emotion Badge (Top Left)
        if (reel.hasVoiceOver) {
            Card(
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f))
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "🎤 ${reel.voiceCharacteristic}",
                        style = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        reel.humanNatureTag,
                        style = TextStyle(color = Color(0xFFFFD700), fontSize = 9.sp)
                    )
                }
            }
        }

        // Profile Match Badge (Top Right)
        Card(
            modifier = Modifier
                .padding(12.dp)
                .align(Alignment.TopEnd),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.6f))
        ) {
            Text(
                "❤️ ${(reel.voiceProfileMatch * 100).toInt()}%",
                modifier = Modifier.padding(8.dp),
                style = TextStyle(
                    color = if (reel.voiceProfileMatch > 0.8f) Color(0xFF00FF00) else Color(0xFFFFD700),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        // Content Description
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
                .padding(bottom = 20.dp)
        ) {
            Text(
                reel.username,
                style = TextStyle(color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            // Emotion indicator
            Text(
                "Mood: ${reel.emotion}",
                style = TextStyle(color = Color(0xFFFFD700), fontSize = 11.sp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                reel.description,
                style = TextStyle(color = Color.White, fontSize = 14.sp)
            )
        }

        // Action Buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .padding(bottom = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ReelAction(Icons.Default.Favorite, "1.2k")
            Spacer(modifier = Modifier.height(20.dp))
            ReelAction(Icons.AutoMirrored.Filled.Message, "45")
            Spacer(modifier = Modifier.height(20.dp))
            ReelAction(Icons.Default.Share, "Share")
        }
    }
}

@Composable
fun ReelAction(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(32.dp))
        Text(label, color = Color.White, fontSize = 12.sp)
    }
}
