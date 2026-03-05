package com.jashanpreet.nexmeet.security

import com.jashanpreet.nexmeet.model.SecurityScore
import com.jashanpreet.nexmeet.model.SecurityLevel

class CyberSecurityScoreManager {
    fun calculateScore(
        deviceSafety: Int,
        networkSafety: Int,
        locationRisk: Int
    ): SecurityScore {
        val total = deviceSafety + networkSafety - locationRisk
        val score = total.coerceIn(0, 100)
        val level = when {
            score < 40 -> SecurityLevel.SAFE_USER
            score < 80 -> SecurityLevel.SECURE_USER
            else -> SecurityLevel.CYBER_GUARDIAN
        }
        return SecurityScore(
            userId = "",
            deviceSafety = deviceSafety,
            networkSafety = networkSafety,
            locationRisk = locationRisk,
            totalScore = score,
            level = level,
            timestamp = System.currentTimeMillis()
        )
    }
}

