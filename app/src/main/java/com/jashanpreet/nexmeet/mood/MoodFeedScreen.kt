package com.jashanpreet.nexmeet.mood

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jashanpreet.nexmeet.model.MoodType

@Composable
fun MoodFeedScreen(onBack: () -> Unit) {
    val engine = remember { MoodFeedEngine() }
    var currentMood by remember { mutableStateOf(MoodType.HAPPY) }
    val feedItems = remember(currentMood) { engine.getFeedForMood(currentMood) }

    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFFFAFAFA)).padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Mood Feed", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            
            TextButton(onClick = onBack) {
                Text("Back")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mood Selector
        ScrollableTabRow(
            selectedTabIndex = currentMood.ordinal,
            containerColor = Color.Transparent,
            edgePadding = 0.dp,
            divider = {}
        ) {
            MoodType.values().forEach { mood ->
                Tab(
                    selected = currentMood == mood,
                    onClick = { currentMood = mood },
                    text = { Text(mood.name.lowercase().capitalize()) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(feedItems) { content ->
                MoodCard(content)
            }
        }
    }
}

@Composable
fun MoodCard(content: MoodContent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                content.category.uppercase(), 
                fontSize = 11.sp, 
                color = Color(0xFF6366F1), 
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(content.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(content.description, color = Color.Gray, fontSize = 14.sp)
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { },
                modifier = Modifier.align(Alignment.End),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("View Content")
            }
        }
    }
}
