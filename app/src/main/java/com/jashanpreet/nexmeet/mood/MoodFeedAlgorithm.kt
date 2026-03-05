package com.jashanpreet.nexmeet.mood

import com.jashanpreet.nexmeet.model.MoodType

class MoodFeedAlgorithm {
    fun getFeedContent(mood: MoodType): List<String> {
        return when (mood) {
            MoodType.HAPPY -> listOf("Funny Reel 1", "Meme 2", "Comedy Post 3")
            MoodType.SAD -> listOf("Motivational Post 1", "Uplifting Story 2", "Positive Quote 3")
            MoodType.FOCUSED -> listOf("Learning Video 1", "Educational Article 2", "Study Tip 3")
            MoodType.ENERGETIC -> listOf("Dance Reel 1", "Workout Challenge 2", "Adventure Story 3")
            MoodType.CALM -> listOf("Relaxing Music 1", "Mindfulness Tip 2", "Nature Photo 3")
        }
    }
}

