package com.jashanpreet.nexmeet.mood

import com.jashanpreet.nexmeet.model.MoodType

class MoodDetector {
    fun detectMood(
        voiceTone: String,
        typingSpeed: Float,
        hourOfDay: Int,
        previousMood: MoodType?
    ): MoodType {
        // Simple logic, replace with ML for production
        return when {
            voiceTone.contains("happy", true) -> MoodType.HAPPY
            voiceTone.contains("sad", true) -> MoodType.SAD
            typingSpeed > 2.0f -> MoodType.ENERGETIC
            hourOfDay in 9..12 -> MoodType.FOCUSED
            previousMood == MoodType.SAD -> MoodType.SAD
            else -> MoodType.CALM
        }
    }
}

