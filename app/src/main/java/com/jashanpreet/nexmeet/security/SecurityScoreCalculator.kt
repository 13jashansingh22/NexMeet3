package com.jashanpreet.nexmeet.security

import android.content.Context
import com.jashanpreet.nexmeet.DeviceSecurityInfo
import com.jashanpreet.nexmeet.CyberSecurityThreatDetector

data class SecurityScore(
    val score: Int,
    val level: String,
    val deviceStatus: String,
    val networkStatus: String,
    val locationRisk: String
)

class SecurityScoreCalculator(private val context: Context) {
    fun calculateScore(): SecurityScore {
        val deviceInfo = DeviceSecurityInfo.getCurrentDeviceInfo(context)
        var score = 100

        // Device Security deductions
        if (!deviceInfo.isDeviceSecure) score -= 30
        if (deviceInfo.isDebugEnabled) score -= 20
        if (deviceInfo.isRootedOrJailbroken) score -= 40
        
        // Mock network and location checks
        val networkScore = if (isNetworkSecure()) 0 else 15
        score -= networkScore
        
        val locationScore = if (isLocationSafe()) 0 else 10
        score -= locationScore

        val finalScore = score.coerceIn(0, 100)
        
        val level = when {
            finalScore > 80 -> "Cyber Guardian"
            finalScore > 50 -> "Secure User"
            else -> "Safe User"
        }

        return SecurityScore(
            score = finalScore,
            level = level,
            deviceStatus = if (deviceInfo.isDeviceSecure) "Secure" else "Vulnerable",
            networkStatus = if (isNetworkSecure()) "Safe" else "Unsecured",
            locationRisk = if (isLocationSafe()) "Low" else "High"
        )
    }

    private fun isNetworkSecure(): Boolean = true
    private fun isLocationSafe(): Boolean = true
}
