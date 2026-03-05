package com.jashanpreet.nexmeet.voice

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashanpreet.nexmeet.model.VoiceProfile

@Composable
fun VoiceProfileScreen(
    viewModel: VoiceProfileViewModel,
    allProfiles: List<VoiceProfile>,
    userId: String
) {
    var showRecorder by remember { mutableStateOf(false) }
    val profile by viewModel.profile.collectAsState()
    val suggestedFriends by viewModel.suggestedFriends.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF0F9FF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Voice Personality Matching", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))
        if (profile == null) {
            Button(
                onClick = { showRecorder = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(0.7f).height(56.dp)
            ) {
                Text("Record Voice Sample")
            }
        } else {
            Text("Your Voice Profile:", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Pitch: ${profile!!.pitch}")
                    Text("Energy: ${profile!!.energy}")
                    Text("Speed: ${profile!!.speakingSpeed}")
                    Text("Emotion: ${profile!!.emotion}")
                    Text("Personality: ${profile!!.personality}")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text("Suggested Friends:", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold))
            Spacer(modifier = Modifier.height(8.dp))
            if (suggestedFriends.isEmpty()) {
                Text("No similar friends found yet.", color = Color(0xFF6B7280))
            } else {
                Column {
                    suggestedFriends.forEach { (friend, score) ->
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text("User: ${friend.userId}", fontWeight = FontWeight.Bold)
                                    Text("Similarity: ${"%.1f".format(score)}%", color = Color(0xFF2563EB))
                                    Text("Personality: ${friend.personality}")
                                    Text("Emotion: ${friend.emotion}")
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showRecorder) {
            VoiceRecorderScreen { audioData ->
                viewModel.processVoice(userId, audioData, allProfiles)
                showRecorder = false
            }
        }
    }
}

