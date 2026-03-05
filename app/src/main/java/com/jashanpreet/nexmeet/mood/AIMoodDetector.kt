package com.jashanpreet.nexmeet.mood

import com.jashanpreet.nexmeet.model.MoodType

class AIMoodDetector {
    fun detectMood(
        voiceTone: String,
        typingSpeed: Float,
        hourOfDay: Int
    ): MoodType {
        // Dummy logic
        return when {
            voiceTone.contains("happy", true) -> MoodType.HAPPY
            voiceTone.contains("sad", true) -> MoodType.SAD
            typingSpeed > 2.0f -> MoodType.ENERGETIC
            hourOfDay in 9..12 -> MoodType.FOCUSED
            else -> MoodType.CALM
        }
    }
}

