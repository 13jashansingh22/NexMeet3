package com.jashanpreet.nexmeet

import android.content.Context
import android.location.Location
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

class CyberSecurityThreatDetector(private val context: Context) {

    private val TAG = "ThreatDetector"

    data class ThreatAnalysis(
        val threatLevel: ThreatLevel,
        val threats: List<String>,
        val recommendations: List<String>,
        val riskScore: Float
    )

    enum class ThreatLevel {
        SAFE,
        WARNING,
        CRITICAL
    }

    fun analyzeLoginThreat(
        deviceInfo: DeviceSecurityInfo,
        loginLocation: LoginLocationInfo,
        previousLoginData: PreviousLoginData?
    ): ThreatAnalysis {

        val threats = mutableListOf<String>()
        val recommendations = mutableListOf<String>()
        var riskScore = 0f

        if (!deviceInfo.isDeviceSecure) {
            threats.add("Device is not secure")
            recommendations.add("Enable device lock")
            riskScore += 20f
        }

        if (deviceInfo.isDebugEnabled) {
            threats.add("Developer mode enabled")
            recommendations.add("Disable developer options")
            riskScore += 15f
        }

        if (previousLoginData != null && loginLocation.location != null) {

            val distance = calculateDistance(
                previousLoginData.latitude,
                previousLoginData.longitude,
                loginLocation.location.latitude,
                loginLocation.location.longitude
            )

            val timeDiff =
                (System.currentTimeMillis() - previousLoginData.timestamp) / 1000 / 60

            if (timeDiff > 0 && distance / timeDiff > 900) {
                threats.add("Impossible travel distance detected")
                recommendations.add("Verify your login")
                riskScore += 25f
            }

            if (distance > 500) {
                threats.add("Login from far location")
                recommendations.add("Confirm your identity")
                riskScore += 15f
            }
        }

        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)

        if (previousLoginData != null) {

            val previousHour = java.util.Calendar.getInstance().apply {
                timeInMillis = previousLoginData.timestamp
            }.get(java.util.Calendar.HOUR_OF_DAY)

            if (abs(hour - previousHour) > 12) {
                threats.add("Unusual login time")
                recommendations.add("Verify login attempt")
                riskScore += 10f
            }
        }

        if (!isNetworkSecure(context)) {
            threats.add("Unsecured network detected")
            recommendations.add("Use secure WiFi or mobile data")
            riskScore += 20f
        }

        if (deviceInfo.isRootedOrJailbroken) {
            threats.add("Device might be rooted")
            recommendations.add("Check device security")
            riskScore += 30f
        }

        val level = when {
            riskScore >= 60 -> ThreatLevel.CRITICAL
            riskScore >= 30 -> ThreatLevel.WARNING
            else -> ThreatLevel.SAFE
        }

        Log.d(TAG, "Threat Score: $riskScore")

        return ThreatAnalysis(
            level,
            threats,
            recommendations,
            minOf(riskScore, 100f)
        )
    }

    private fun calculateDistance(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Float {

        val result = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, result)
        return result[0] / 1000
    }

    private fun isNetworkSecure(context: Context): Boolean {
        return true
    }
}


data class DeviceSecurityInfo(
    val isDeviceSecure: Boolean,
    val isDebugEnabled: Boolean,
    val isRootedOrJailbroken: Boolean,
    val osVersion: Int = Build.VERSION.SDK_INT,
    val isEncrypted: Boolean
) {

    companion object {

        fun getCurrentDeviceInfo(context: Context): DeviceSecurityInfo {

            return DeviceSecurityInfo(
                isDeviceSecure = isDeviceSecured(context),
                isDebugEnabled = Settings.Secure.getInt(
                    context.contentResolver,
                    Settings.Global.ADB_ENABLED,
                    0
                ) == 1,
                isRootedOrJailbroken = checkRoot(),
                osVersion = Build.VERSION.SDK_INT,
                isEncrypted = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
            )
        }

        private fun isDeviceSecured(context: Context): Boolean {

            val keyguard =
                context.getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager

            return keyguard.isDeviceSecure
        }

        private fun checkRoot(): Boolean {

            val paths = arrayOf(
                "/system/app/Superuser.apk",
                "/system/xbin/su",
                "/system/bin/su"
            )

            return paths.any { java.io.File(it).exists() }
        }
    }
}


data class LoginLocationInfo(
    val location: Location?,
    val country: String,
    val city: String,
    val timezone: String
)


data class PreviousLoginData(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val deviceId: String
)


@Composable
fun SuspiciousLoginDetectionScreen(
    threatAnalysis: CyberSecurityThreatDetector.ThreatAnalysis,
    onContinue: () -> Unit,
    onCancel: () -> Unit
) {

    val threatColor = when (threatAnalysis.threatLevel) {
        CyberSecurityThreatDetector.ThreatLevel.SAFE -> Color(0xFF10B981)
        CyberSecurityThreatDetector.ThreatLevel.WARNING -> Color(0xFFF59E0B)
        CyberSecurityThreatDetector.ThreatLevel.CRITICAL -> Color(0xFFDC2626)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .background(Color.White),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            "Security Check",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(24.dp))

        Icon(
            imageVector = when (threatAnalysis.threatLevel) {
                CyberSecurityThreatDetector.ThreatLevel.SAFE -> Icons.Default.CheckCircle
                CyberSecurityThreatDetector.ThreatLevel.WARNING -> Icons.Default.Warning
                CyberSecurityThreatDetector.ThreatLevel.CRITICAL -> Icons.Default.Error
            },
            contentDescription = null,
            tint = threatColor,
            modifier = Modifier.size(80.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        LinearProgressIndicator(
            progress = threatAnalysis.riskScore / 100f,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = threatColor,
            trackColor = Color(0xFFE5E7EB)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text("Risk Score: ${threatAnalysis.riskScore.toInt()}/100")

        Spacer(modifier = Modifier.height(24.dp))

        threatAnalysis.threats.forEach {

            Text(
                text = "• $it",
                color = Color.Red,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row {

            OutlinedButton(onClick = onCancel) {

                Text("Cancel")

            }

            Spacer(modifier = Modifier.width(16.dp))

            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(threatColor)
            ) {

                Text("Continue")

            }

        }
    }
}