package com.jashanpreet.nexmeet.chat

import com.jashanpreet.nexmeet.HumanNature

data class UserSummary(
    val username: String,
    val interests: List<String>,
    val nature: HumanNature,
    val recentActivity: String
)

class IcebreakerGenerator {
    fun generateStarters(userA: UserSummary, userB: UserSummary): List<String> {
        val starters = mutableListOf<String>()
        
        // Shared Interests
        val sharedInterests = userA.interests.intersect(userB.interests)
        if (sharedInterests.isNotEmpty()) {
            starters.add("Hey! I saw you also like ${sharedInterests.first()} projects. Any recent ${sharedInterests.first()} work you're excited about?")
        }
        
        // Personality Type
        if (userA.nature == userB.nature) {
            starters.add("We both seem to be ${userA.nature.name.lowercase()} types. High five! 🙌")
        }
        
        // Recent Activity
        if (userB.recentActivity.isNotBlank()) {
            starters.add("Your recent activity with ${userB.recentActivity} looks super interesting. Tell me more about it!")
        }
        
        // Default
        starters.add("Hi ${userB.username}! Excited to connect and chat about shared vibes.")
        
        return starters.take(3)
    }
}
