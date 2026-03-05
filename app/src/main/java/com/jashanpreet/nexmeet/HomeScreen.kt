package com.jashanpreet.nexmeet

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.google.firebase.auth.FirebaseAuth

data class Story(val id: Int, val name: String, val color: Color, val isUser: Boolean = false)

data class Post(
    val id: Int,
    val username: String,
    val location: String,
    val contentColor: Color,
    var likesCount: Int,
    val description: String,
    var isLiked: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    auth: FirebaseAuth,
    onLogout: () -> Unit,
    onProfileClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onDiscoveryClick: () -> Unit
) {

    val user = auth.currentUser
    val context = LocalContext.current

    val stories = remember {
        listOf(
            Story(1, "Your story", Color.Gray, true),
            Story(2, "daljeet", Color(0xFFE4405F)),
            Story(3, "brahmjot", Color(0xFFF77737)),
            Story(4, "tarun", Color(0xFFFD1D1D)),
            Story(5, "amrit", Color(0xFF833AB4))
        )
    }

    val posts = remember {
        mutableStateListOf(
            Post(1, "yavika", "India", Color(0xFF6366F1), 1200, "Exploring NexMeet 🚀"),
            Post(2, "jashan", "Punjab", Color(0xFF8B5CF6), 820, "Coding NexMeet late night 💻")
        )
    }

    var showPostDialog by remember { mutableStateOf(false) }

    Scaffold(

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "NexMeet",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {

                    IconButton(onClick = { showPostDialog = true }) {
                        Icon(Icons.Outlined.AddBox, contentDescription = "Add")
                    }

                    IconButton(onClick = { }) {
                        Icon(Icons.Outlined.FavoriteBorder, contentDescription = "Activity")
                    }

                    IconButton(onClick = onLogout) {
                        Icon(Icons.Filled.Logout, contentDescription = "Logout", tint = Color.Red)
                    }

                }
            )
        },

        bottomBar = {

            BottomAppBar {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {

                    IconButton(onClick = {}) {
                        Icon(Icons.Filled.Home, contentDescription = "Home")
                    }

                    IconButton(onClick = onDiscoveryClick) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                    }

                    IconButton(onClick = {}) {
                        Icon(Icons.Outlined.PlayCircle, contentDescription = "Reels")
                    }

                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                    }

                    IconButton(onClick = onProfileClick) {

                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.LightGray),
                            contentAlignment = Alignment.Center
                        ) {

                            Text(
                                user?.email?.take(1)?.uppercase() ?: "U",
                                fontWeight = FontWeight.Bold
                            )

                        }

                    }

                }

            }

        }

    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            item {

                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {

                    items(stories) {
                        StoryItem(it)
                    }

                }

                Divider()

            }

            items(posts) { post ->

                PostItem(post)

            }

        }

    }

}

@Composable
fun PostItem(post: Post) {

    var isLiked by remember { mutableStateOf(post.isLiked) }
    var likesCount by remember { mutableStateOf(post.likesCount) }

    Column {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(35.dp)
                    .clip(CircleShape)
                    .background(Color.Gray),
                contentAlignment = Alignment.Center
            ) {

                Text(post.username.take(1).uppercase())

            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {

                Text(post.username, fontWeight = FontWeight.Bold)
                Text(post.location, fontSize = 12.sp, color = Color.Gray)

            }

            IconButton(onClick = {}) {
                Icon(Icons.Filled.MoreVert, contentDescription = "")
            }

        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(post.contentColor)
        )

        Row {

            IconButton(onClick = {

                isLiked = !isLiked

                if (isLiked) likesCount++ else likesCount--

            }) {

                Icon(
                    if (isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "",
                    tint = if (isLiked) Color.Red else Color.Black
                )

            }

            IconButton(onClick = {}) {
                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "")
            }

            IconButton(onClick = {}) {
                Icon(Icons.Outlined.Share, contentDescription = "")
            }

            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = {}) {
                Icon(Icons.Outlined.BookmarkBorder, contentDescription = "")
            }

        }

        Column(modifier = Modifier.padding(horizontal = 12.dp)) {

            Text("$likesCount likes", fontWeight = FontWeight.Bold)

            Row {

                Text(post.username, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.width(5.dp))

                Text(post.description)

            }

            Spacer(modifier = Modifier.height(16.dp))

        }

    }

}

@Composable
fun StoryItem(story: Story) {

    Column(
        modifier = Modifier.padding(horizontal = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(70.dp)
                .border(
                    2.dp,
                    Brush.linearGradient(
                        listOf(
                            Color(0xFFF9CE34),
                            Color(0xFFEE2A7B),
                            Color(0xFF6228D7)
                        )
                    ),
                    CircleShape
                )
                .padding(4.dp)
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {

                Text(story.name.take(1).uppercase())

            }

        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(story.name, fontSize = 11.sp)

    }

}