package com.jashanpreet.nexmeet.model

import com.jashanpreet.nexmeet.VoiceEmotion
import com.jashanpreet.nexmeet.HumanNature

data class VoiceProfile(
    val userId: String = "",
    val voiceEmotion: VoiceEmotion = VoiceEmotion.NEUTRAL,
    val humanNature: HumanNature = HumanNature.NEUTRAL,
    val pitchLevel: Float = 0f,
    val energyLevel: Float = 0f,
    val speakingRate: Float = 0f,
    val confidenceScore: Float = 0f,
    val timestamp: Long = System.currentTimeMillis()
)
