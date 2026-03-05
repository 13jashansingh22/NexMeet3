package com.jashanpreet.nexmeet.security

import com.jashanpreet.nexmeet.model.SecurityScore
import com.jashanpreet.nexmeet.model.SecurityLevel

class CyberSecurityScoreSystem {
    fun evaluateDeviceSafety(isDeviceLocked: Boolean, isDevMode: Boolean, isRooted: Boolean): Int {
        var score = 40
        if (isDeviceLocked) score += 30 else score -= 20
        if (!isDevMode) score += 10 else score -= 10
        if (!isRooted) score += 20 else score -= 30
        return score.coerceIn(0, 100)
    }

    fun evaluateNetworkSafety(isSecureNetwork: Boolean): Int {
        return if (isSecureNetwork) 30 else 10
    }

    fun evaluateLocationRisk(isUnusualLocation: Boolean): Int {
        return if (isUnusualLocation) 30 else 10
    }

    fun calculateTotalScore(deviceSafety: Int, networkSafety: Int, locationRisk: Int): SecurityScore {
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

