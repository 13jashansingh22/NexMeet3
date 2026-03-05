package com.jashanpreet.nexmeet

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object AuthOptions : Screen("auth_options")
    object GoogleLogin : Screen("google_login")
    object OTPLogin : Screen("otp_login")
    object FaceLock : Screen("face_lock")
    object FingerprintLogin : Screen("fingerprint_login")
    object DeviceLock : Screen("device_lock")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object Settings : Screen("settings")
    object EditProfile : Screen("edit_profile")
    object Discovery : Screen("discovery")
    object Reels : Screen("reels")
    
    // Advanced AI Screens
    object VoiceScan : Screen("voice_scan")
    object MoodFeed : Screen("mood_feed")
    object SecurityDashboard : Screen("security_dashboard")
    object SuggestedConnections : Screen("suggested_connections")
}
