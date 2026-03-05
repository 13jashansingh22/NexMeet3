package com.jashanpreet.nexmeet.security

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SecurityDashboardScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val calculator = remember { SecurityScoreCalculator(context) }
    val scoreData = remember { mutableStateOf(calculator.calculateScore()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFAFAFA))
            .padding(16.dp)
    ) {
        Text(
            "Security Dashboard",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Total Score Circle
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .background(
                            color = when {
                                scoreData.value.score > 80 -> Color(0xFF10B981)
                                scoreData.value.score > 50 -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }.copy(alpha = 0.1f),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "${scoreData.value.score}",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                scoreData.value.score > 80 -> Color(0xFF10B981)
                                scoreData.value.score > 50 -> Color(0xFFF59E0B)
                                else -> Color(0xFFEF4444)
                            }
                        )
                        Text("Safety Score", fontSize = 12.sp, color = Color.Gray)
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))
                
                Text(
                    scoreData.value.level,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text("Security Breakdown", fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.height(12.dp))

        SecurityItem("Device Safety", scoreData.value.deviceStatus)
        SecurityItem("Network Safety", scoreData.value.networkStatus)
        SecurityItem("Location Risk", scoreData.value.locationRisk)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
        ) {
            Text("Back to Home")
        }
    }
}

@Composable
fun SecurityItem(label: String, status: String) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(label, color = Color.Gray)
            Text(
                status, 
                fontWeight = FontWeight.Bold,
                color = if (status == "Secure" || status == "Safe" || status == "Low") Color(0xFF10B981) else Color(0xFFEF4444)
            )
        }
    }
}
