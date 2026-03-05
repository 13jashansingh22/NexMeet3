package com.jashanpreet.nexmeet.mood

import com.jashanpreet.nexmeet.model.MoodType

data class MoodContent(
    val title: String,
    val description: String,
    val imageUrl: String = "",
    val category: String,
    val moodTag: MoodType
)

class MoodFeedEngine {
    private val allPosts = listOf(
        MoodContent("The Art of Happiness", "Finding joy in the small things every day.", "", "Lifestyle", MoodType.HAPPY),
        MoodContent("Why Being Focused Matters", "A guide to deep work and high productivity.", "", "Work", MoodType.FOCUSED),
        MoodContent("The Silence of the Night", "Reflections on solitude and healing.", "", "Mental Health", MoodType.SAD),
        MoodContent("Workout Routine for Beginners", "Get moving and feel the burn!", "", "Fitness", MoodType.ENERGETIC),
        MoodContent("Guided Meditation", "Relax your mind and find your inner peace.", "", "Self-care", MoodType.CALM),
        MoodContent("Overcoming Failure", "Failure is not the end, it's a stepping stone.", "", "Motivation", MoodType.SAD),
        MoodContent("The Science of Flow", "How to stay in the zone for hours.", "", "Science", MoodType.FOCUSED),
        MoodContent("Funny Cat Compilation", "Lighten up your mood with some feline fun!", "", "Entertainment", MoodType.HAPPY)
    )

    fun getFeedForMood(mood: MoodType): List<MoodContent> {
        return when (mood) {
            MoodType.SAD -> allPosts.filter { it.moodTag == MoodType.HAPPY || it.description.contains("Motivation") || it.description.contains("healing") }
            MoodType.HAPPY -> allPosts.filter { it.moodTag == MoodType.HAPPY || it.category == "Entertainment" }
            MoodType.FOCUSED -> allPosts.filter { it.moodTag == MoodType.FOCUSED || it.category == "Science" }
            MoodType.ENERGETIC -> allPosts.filter { it.moodTag == MoodType.ENERGETIC || it.category == "Fitness" }
            MoodType.CALM -> allPosts.filter { it.moodTag == MoodType.CALM || it.category == "Self-care" }
        }
    }
}
