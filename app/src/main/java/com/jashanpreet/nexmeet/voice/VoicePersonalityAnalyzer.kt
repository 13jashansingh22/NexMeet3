package com.jashanpreet.nexmeet.voice

import com.jashanpreet.nexmeet.model.*
import kotlin.math.abs

class VoicePersonalityAnalyzer {
    fun analyzeVoice(
        audioData: ByteArray
    ): VoiceProfile {
        // Dummy analysis logic (replace with real ML/audio analysis)
        val pitch = 180f + (audioData.size % 40)
        val energy = 0.5f + (audioData.size % 50) / 100f
        val speakingSpeed = 1.0f + (audioData.size % 30) / 10f
        val tone = if (pitch > 200) "Bright" else "Warm"
        val emotion = when ((audioData.size % 4)) {
            0 -> EmotionType.HAPPY
            1 -> EmotionType.CALM
            2 -> EmotionType.EXCITED
            else -> EmotionType.SAD
        }
        val personality = when ((audioData.size % 4)) {
            0 -> PersonalityType.INTROVERT
            1 -> PersonalityType.EXTROVERT
            2 -> PersonalityType.CREATIVE
            else -> PersonalityType.ANALYTICAL
        }
        return VoiceProfile(
            userId = "",
            pitch = pitch,
            energy = energy,
            speakingSpeed = speakingSpeed,
            tone = tone,
            emotion = emotion,
            personality = personality,
            timestamp = System.currentTimeMillis()
        )
    }

    fun matchProfiles(
        userProfile: VoiceProfile,
        allProfiles: List<VoiceProfile>
    ): List<Pair<VoiceProfile, Float>> {
        // Simple similarity scoring
        return allProfiles.map { other ->
            val score = calculateSimilarity(userProfile, other)
            other to score
        }.sortedByDescending { it.second }
    }

    private fun calculateSimilarity(a: VoiceProfile, b: VoiceProfile): Float {
        var score = 0f
        if (a.emotion == b.emotion) score += 0.2f
        if (a.personality == b.personality) score += 0.3f
        score += 1f - abs(a.pitch - b.pitch) / 200f
        score += 1f - abs(a.energy - b.energy)
        score += 1f - abs(a.speakingSpeed - b.speakingSpeed) / 2f
        return (score / 4f) * 100f // 0-100
    }
}

