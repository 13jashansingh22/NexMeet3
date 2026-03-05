package com.jashanpreet.nexmeet.networking

import com.jashanpreet.nexmeet.model.VoiceProfile
import com.jashanpreet.nexmeet.HumanNature

data class UserRecommendation(
    val userId: String,
    val username: String,
    val similarityScore: Int,
    val interests: List<String>,
    val nature: HumanNature
)

class FriendRecommendationEngine {
    fun getTopMatches(
        currentUserId: String,
        currentUserInterests: List<String>,
        currentVoiceProfile: VoiceProfile,
        allUsers: List<UserRecommendation>
    ): List<UserRecommendation> {
        return allUsers
            .filter { it.userId != currentUserId }
            .map { user ->
                var score = 0
                
                // Interest matching
                val sharedInterests = user.interests.intersect(currentUserInterests).size
                score += sharedInterests * 15
                
                // Nature matching
                if (user.nature == currentVoiceProfile.humanNature) {
                    score += 20
                }
                
                // Behavior patterns and activity bonus (mocked)
                score += (0..20).random()
                
                user.copy(similarityScore = score.coerceIn(0, 100))
            }
            .sortedByDescending { it.similarityScore }
            .take(5)
    }
}
