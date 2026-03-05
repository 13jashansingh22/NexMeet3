package com.jashanpreet.nexmeet.model

data class UserConnection(
    val userId: String,
    val interests: List<String>,
    val skills: List<String>,
    val personality: PersonalityType,
    val voiceTone: String,
    val behaviorScore: Float
)

