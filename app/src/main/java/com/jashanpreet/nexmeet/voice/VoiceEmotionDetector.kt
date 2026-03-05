package com.jashanpreet.nexmeet.voice

import com.jashanpreet.nexmeet.model.VoiceProfile
import com.jashanpreet.nexmeet.model.EmotionType
import com.jashanpreet.nexmeet.model.PersonalityType
import kotlin.math.abs

class VoiceEmotionDetector {
    fun extractFeatures(audioData: ByteArray): Triple<Float, Float, Float> {
        // Dummy feature extraction (replace with real audio analysis)
        val pitch = 180f + (audioData.size % 40)
        val energy = 0.5f + (audioData.size % 50) / 100f
        val speakingSpeed = 1.0f + (audioData.size % 30) / 10f
        return Triple(pitch, energy, speakingSpeed)
    }

    fun detectEmotion(audioData: ByteArray): EmotionType {
        // Dummy emotion detection
        return when ((audioData.size % 5)) {
            0 -> EmotionType.HAPPY
            1 -> EmotionType.CALM
            2 -> EmotionType.EXCITED
            3 -> EmotionType.SAD
            else -> EmotionType.CALM
        }
    }

    fun predictPersonality(audioData: ByteArray): PersonalityType {
        // Dummy personality prediction
        return when ((audioData.size % 4)) {
            0 -> PersonalityType.INTROVERT
            1 -> PersonalityType.EXTROVERT
            2 -> PersonalityType.CREATIVE
            else -> PersonalityType.ANALYTICAL
        }
    }

    fun createVoiceProfile(userId: String, audioData: ByteArray): VoiceProfile {
        val (pitch, energy, speed) = extractFeatures(audioData)
        val emotion = detectEmotion(audioData)
        val personality = predictPersonality(audioData)
        return VoiceProfile(
            userId = userId,
            pitch = pitch,
            energy = energy,
            speakingSpeed = speed,
            tone = if (pitch > 200) "Bright" else "Warm",
            emotion = emotion,
            personality = personality,
            timestamp = System.currentTimeMillis()
        )
    }

    fun similarityScore(a: VoiceProfile, b: VoiceProfile): Float {
        var score = 0f
        if (a.emotion == b.emotion) score += 0.2f
        if (a.personality == b.personality) score += 0.3f
        score += 1f - abs(a.pitch - b.pitch) / 200f
        score += 1f - abs(a.energy - b.energy)
        score += 1f - abs(a.speakingSpeed - b.speakingSpeed) / 2f
        return (score / 4f) * 100f // 0-100
    }
}

