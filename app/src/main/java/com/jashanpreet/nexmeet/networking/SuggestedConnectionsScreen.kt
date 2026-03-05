package com.jashanpreet.nexmeet.networking

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashanpreet.nexmeet.HumanNature

@Composable
fun SuggestedConnectionsScreen(onConnect: (UserRecommendation) -> Unit, onBack: () -> Unit) {
    val recommendations = remember {
        mutableStateListOf(
            UserRecommendation("1", "Aman Preet", 95, listOf("AI", "Music"), HumanNature.CREATIVE),
            UserRecommendation("2", "Rahul Sharma", 88, listOf("Coding", "Gaming"), HumanNature.ANALYTICAL),
            UserRecommendation("3", "Simran Kaur", 72, listOf("Cooking", "Nature"), HumanNature.EMPATHETIC),
            UserRecommendation("4", "Priya Singh", 65, listOf("Travel", "Photography"), HumanNature.EXTROVERTED)
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAFAFA)).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Suggested Connections", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            
            TextButton(onClick = onBack) {
                Text("Back")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Based on your AI Personality Profile", color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(24.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(recommendations) { recommendation ->
                ConnectionCard(recommendation, onConnect = { onConnect(recommendation) })
            }
        }
    }
}

@Composable
fun ConnectionCard(recommendation: UserRecommendation, onConnect: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(60.dp).background(Color(0xFF6366F1), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("${recommendation.username.first()}", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(recommendation.username, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("${recommendation.similarityScore}% Compatibility", color = Color(0xFF10B981), fontSize = 12.sp)
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    "Interests: ${recommendation.interests.joinToString(", ")}", 
                    fontSize = 11.sp, 
                    color = Color.Gray
                )
            }
            
            IconButton(onClick = onConnect) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add", tint = Color(0xFF6366F1))
            }
        }
    }
}
