package com.jashanpreet.nexmeet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.view.WindowCompat
import com.google.firebase.auth.FirebaseAuth
import com.jashanpreet.nexmeet.mood.MoodFeedScreen
import com.jashanpreet.nexmeet.networking.SuggestedConnectionsScreen
import com.jashanpreet.nexmeet.security.SecurityDashboardScreen
import com.jashanpreet.nexmeet.voice.VoiceScanScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
        }

        setContent {
            NexMeetTheme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding(),
                    color = Color.White
                ) {
                    NexMeetApp()
                }
            }
        }
    }
}

@Suppress("ASSIGNED_BUT_NEVER_ACCESSED_VARIABLE", "UNUSED_VALUE")
@Composable
fun NexMeetApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    val auth = FirebaseAuth.getInstance()

    when (currentScreen) {
        is Screen.Login -> {
            LoginScreen(
                auth = auth,
                onLoginSuccess = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.Home -> {
            HomeScreen(
                auth = auth,
                onLogout = {
                    auth.signOut()
                    currentScreen = Screen.Login
                },
                onProfileClick = {
                    currentScreen = Screen.Profile
                },
                onSettingsClick = {
                    currentScreen = Screen.Settings
                },
                onDiscoveryClick = {
                    currentScreen = Screen.Discovery
                }
            )
        }
        is Screen.Profile -> {
            ProfileScreen(
                auth = auth,
                onBackClick = {
                    currentScreen = Screen.Home
                },
                onEditProfileClick = {
                    currentScreen = Screen.EditProfile
                }
            )
        }
        is Screen.Settings -> {
            SettingsScreen(
                onBackClick = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.EditProfile -> {
            EditProfileScreen(
                onBack = {
                    currentScreen = Screen.Profile
                }
            )
        }
        is Screen.Discovery -> {
            DiscoveryScreen(
                onBack = {
                    currentScreen = Screen.Home
                },
                onReelsClick = {
                    currentScreen = Screen.Reels
                }
            )
        }
        is Screen.Reels -> {
            ReelsScreen(
                onBack = {
                    currentScreen = Screen.Discovery
                }
            )
        }
        
        // Advanced AI Screen Navigations
        is Screen.VoiceScan -> {
            VoiceScanScreen(
                onProfileCreated = { _ ->
                    currentScreen = Screen.Home
                },
                onBack = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.MoodFeed -> {
            MoodFeedScreen(
                onBack = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.SecurityDashboard -> {
            SecurityDashboardScreen(
                onBack = {
                    currentScreen = Screen.Home
                }
            )
        }
        is Screen.SuggestedConnections -> {
            SuggestedConnectionsScreen(
                onConnect = { _ ->
                    // Logic for connecting
                },
                onBack = {
                    currentScreen = Screen.Home
                }
            )
        }
        else -> {
            // Handle other screens or default
        }
    }
}

@Composable
fun NexMeetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        content = content
    )
}
