package com.jashanpreet.nexmeet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class HelpPost(
    val username: String,
    val text: String
)

@Composable
fun CommunityFeedScreen() {
    val posts = listOf(
        HelpPost("Rahul", "Need blood donor in Delhi urgent"),
        HelpPost("Simran", "Looking for job in IT field"),
        HelpPost("Aman", "Need second hand laptop"),
        HelpPost("Priya", "Looking for room partner")
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize()
    ) {
        items(posts) {
            PostCard(it)
        }
    }
}

@Composable
fun PostCard(post: HelpPost) {
    var likes by remember { mutableStateOf(0) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(15.dp)
        ) {
            Text(
                text = post.username,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(post.text)
            Spacer(modifier = Modifier.height(15.dp))
            Row {
                Button(
                    onClick = { likes++ }
                ) {
                    Text("❤️ $likes")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(onClick = { }) {
                    Text("💬 Comment")
                }
                Spacer(modifier = Modifier.width(10.dp))
                Button(onClick = { }) {
                    Text("🤝 Help")
                }
            }
        }
    }
}
