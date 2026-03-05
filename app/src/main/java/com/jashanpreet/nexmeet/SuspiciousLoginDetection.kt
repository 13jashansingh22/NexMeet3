package com.jashanpreet.nexmeet

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Suspicious Login Detection System
 * Real-time detection of suspicious login attempts
 */
class SuspiciousLoginDetectionSystem(context: Context) {

    private val TAG = "SuspiciousLoginDetection"
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "login_history",
        Context.MODE_PRIVATE
    )

    data class LoginEvent(
        val timestamp: Long,
        val deviceId: String,
        val ipAddress: String,
        val location: String,
        val latitude: Double,
        val longitude: Double,
        val deviceName: String,
        val osVersion: String
    )

    data class SuspiciousActivity(
        val isSuspicious: Boolean,
        val reason: String,
        val confidence: Float, // 0-100
        val requiredVerification: VerificationType,
        val alerts: List<String>
    )

    enum class VerificationType {
        NONE,
        EMAIL,
        OTP,
        BIOMETRIC,
        SECURITY_QUESTIONS
    }

    /**
     * Detect suspicious login attempt
     */
    fun detectSuspiciousLogin(currentLogin: LoginEvent): SuspiciousActivity {
        val previousLogins = getLoginHistory()
        val alerts = mutableListOf<String>()
        var suspicionScore = 0f
        var requiredVerification = VerificationType.NONE

        if (previousLogins.isEmpty()) {
            // First login from this device/location
            return SuspiciousActivity(
                isSuspicious = false,
                reason = "New device/location",
                confidence = 0f,
                requiredVerification = VerificationType.NONE,
                alerts = emptyList()
            )
        }

        val lastLogin = previousLogins.last()

        // Check 1: Unknown Device
        if (currentLogin.deviceId != lastLogin.deviceId) {
            alerts.add("Login from new device: ${currentLogin.deviceName}")
            suspicionScore += 15f
            requiredVerification = VerificationType.EMAIL
        }

        // Check 2: New Location
        val distanceDiff = calculateDistance(
            lastLogin.latitude,
            lastLogin.longitude,
            currentLogin.latitude,
            currentLogin.longitude
        )

        if (distanceDiff > 50) { // 50 km away
            alerts.add("Login from new location: ${currentLogin.location}")
            suspicionScore += 20f
            if (requiredVerification == VerificationType.NONE) {
                requiredVerification = VerificationType.OTP
            }
        }

        // Check 3: Unusual Time

        val currentHour = java.util.Calendar.getInstance()
            .get(java.util.Calendar.HOUR_OF_DAY)

        if (isUnusualLoginTime(currentHour)) {
            alerts.add("Unusual login time")
            suspicionScore += 10f
        }

        // Check 4: Multiple Failed Attempts
        val failedAttempts = getFailedAttemptCount()
        if (failedAttempts > 3) {
            alerts.add("Multiple failed login attempts detected")
            suspicionScore += 25f
            requiredVerification = VerificationType.BIOMETRIC
        }

        // Check 5: Known VPN/Proxy
        if (isVPNDetected(currentLogin.ipAddress)) {
            alerts.add("VPN or Proxy detected")
            suspicionScore += 15f
        }

        // Check 6: Brute Force Pattern
        if (isBruteForcePattern(previousLogins, currentLogin)) {
            alerts.add("Brute force pattern detected")
            suspicionScore += 30f
            requiredVerification = VerificationType.BIOMETRIC
        }

        // Check 7: Impossible Travel
        val timeDiff = (currentLogin.timestamp - lastLogin.timestamp) / 1000 / 60 // minutes
        if (timeDiff > 0 && distanceDiff / timeDiff > 900) { // km/minute is impossible
            alerts.add("Impossible travel distance detected")
            suspicionScore += 40f
            requiredVerification = VerificationType.SECURITY_QUESTIONS
        }

        val isSuspicious = suspicionScore >= 30

        Log.d(TAG, "Suspicious Login Detection: Score=$suspicionScore, Suspicious=$isSuspicious")

        return SuspiciousActivity(
            isSuspicious = isSuspicious,
            reason = when {
                suspicionScore >= 60 -> "High-risk login attempt detected"
                suspicionScore >= 30 -> "Unusual login pattern detected"
                else -> "Login appears normal"
            },
            confidence = minOf(suspicionScore, 100f),
            requiredVerification = requiredVerification,
            alerts = alerts
        )
    }

    /**
     * Record login event
     */
    fun recordLoginEvent(
        loginEvent: LoginEvent,
        success: Boolean
    ) {
        if (success) {
            saveLoginToHistory(loginEvent)
            resetFailedAttemptCount()
        } else {
            incrementFailedAttemptCount()
        }
    }

    private fun isUnusualLoginTime(currentHour: Int): Boolean {
        // Check if login is during unusual hours (midnight to 5 AM)
        return currentHour in 0..4
    }

    private fun isVPNDetected(@Suppress("UNUSED_PARAMETER") ipAddress: String): Boolean {
        // Check against known VPN IP ranges
        // This is a simplified implementation
        return false
    }

    private fun isBruteForcePattern(
        previousLogins: List<LoginEvent>,
        currentLogin: LoginEvent
    ): Boolean {
        // Check if there are multiple login attempts in a short time
        val recentLogins = previousLogins.filter {
            (currentLogin.timestamp - it.timestamp) < 5 * 60 * 1000 // 5 minutes
        }
        return recentLogins.size > 5
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        android.location.Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0] / 1000 // convert to km
    }

    private fun saveLoginToHistory(loginEvent: LoginEvent) {
        val history = getLoginHistory().toMutableList()
        history.add(loginEvent)

        // Keep only last 30 logins
        if (history.size > 30) {
            history.removeAt(0)
        }

        prefs.edit().putString("login_history", history.toString()).apply()
    }

    private fun getLoginHistory(): List<LoginEvent> {
        // In production, use Room database or Firebase
        return emptyList()
    }

    private fun getFailedAttemptCount(): Int {
        return prefs.getInt("failed_attempts", 0)
    }

    private fun incrementFailedAttemptCount() {
        val current = getFailedAttemptCount()
        prefs.edit().putInt("failed_attempts", current + 1).apply()
    }

    private fun resetFailedAttemptCount() {
        prefs.edit().putInt("failed_attempts", 0).apply()
    }
}

/**
 * Email Verification System for Suspicious Logins
 */
@Composable
fun EmailVerificationScreen(
    email: String,
    onVerified: () -> Unit
) {
    var verificationCode by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var showResend by remember { mutableStateOf(false) }
    var timeRemaining by remember { mutableStateOf(60) }

    LaunchedEffect(Unit) {
        while (timeRemaining > 0) {
            kotlinx.coroutines.delay(1000)
            timeRemaining--
        }
        showResend = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFFFF))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            Icons.Default.MailOutline,
            contentDescription = "Email",
            modifier = Modifier.size(80.dp),
            tint = Color(0xFF3B82F6)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Verify your email",
            style = TextStyle(
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1F2937)
            )
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            "We sent a verification code to\n$email",
            style = TextStyle(
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            ),
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = verificationCode,
            onValueChange = { if (it.length <= 6) verificationCode = it },
            label = { Text("Enter code") },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (showResend) {
            TextButton(
                onClick = {
                    timeRemaining = 60
                    showResend = false
                }
            ) {
                Text("Resend Code")
            }
        } else {
            Text(
                "Resend in $timeRemaining seconds",
                style = TextStyle(
                    fontSize = 12.sp,
                    color = Color(0xFF9CA3AF)
                )
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = {
                if (verificationCode.length == 6) {
                    isLoading = true
                    onVerified()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            enabled = verificationCode.length == 6 && !isLoading
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Verify Email")
            }
        }
    }
}

