package com.jashanpreet.nexmeet.security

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
import com.jashanpreet.nexmeet.model.SecurityScore
import com.jashanpreet.nexmeet.model.SecurityLevel

@Composable
fun SecurityScoreScreen(
    score: SecurityScore
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Cyber Security Score", style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold))
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Device Safety: ${score.deviceSafety}", style = TextStyle(fontSize = 16.sp))
                Text("Network Safety: ${score.networkSafety}", style = TextStyle(fontSize = 16.sp))
                Text("Location Risk: ${score.locationRisk}", style = TextStyle(fontSize = 16.sp))
                Spacer(modifier = Modifier.height(12.dp))
                Text("Total Score: ${score.totalScore}", style = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold))
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = score.totalScore / 100f,
                    modifier = Modifier.fillMaxWidth().height(10.dp),
                    color = when (score.level) {
                        SecurityLevel.SAFE_USER -> Color(0xFF60A5FA)
                        SecurityLevel.SECURE_USER -> Color(0xFF10B981)
                        SecurityLevel.CYBER_GUARDIAN -> Color(0xFFF59E42)
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("Level: ${score.level}", style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
            }
        }
    }
}

