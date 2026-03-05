package com.jashanpreet.nexmeet.model

data class SecurityScore(
    val userId: String,
    val deviceSafety: Int,
    val networkSafety: Int,
    val locationRisk: Int,
    val totalScore: Int,
    val level: SecurityLevel,
    val timestamp: Long
)

enum class SecurityLevel {
    SAFE_USER, SECURE_USER, CYBER_GUARDIAN
}

