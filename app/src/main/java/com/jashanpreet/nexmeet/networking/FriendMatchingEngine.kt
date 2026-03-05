package com.jashanpreet.nexmeet.networking

import com.jashanpreet.nexmeet.model.VoiceProfile
import kotlin.math.abs
import kotlin.math.sqrt

class FriendMatchingEngine {

    fun calculateSimilarity(userA: VoiceProfile, userB: VoiceProfile): Float {
        // Voice characteristics similarity (0..1)
        val pitchSim = 1f - (abs(userA.pitchLevel - userB.pitchLevel) / 100f)
        val energySim = 1f - (abs(userA.energyLevel - userB.energyLevel) / 100f)
        val rateSim = 1f - (abs(userA.speakingRate - userB.speakingRate) / 100f)
        
        val voiceSim = (pitchSim + energySim + rateSim) / 3f
        
        // Emotion match (bonus)
        val emotionMatch = if (userA.voiceEmotion == userB.voiceEmotion) 0.1f else 0f
        
        // Human Nature match (bonus)
        val natureMatch = if (userA.humanNature == userB.humanNature) 0.1f else 0f
        
        return (voiceSim * 0.8f + emotionMatch + natureMatch).coerceIn(0f, 1f) * 100f
    }

    fun getSuggestedFriends(
        currentUserProfile: VoiceProfile,
        allUserProfiles: List<VoiceProfile>
    ): List<Pair<VoiceProfile, Float>> {
        return allUserProfiles
            .filter { it.userId != currentUserProfile.userId }
            .map { it to calculateSimilarity(currentUserProfile, it) }
            .sortedByDescending { it.second }
            .take(10)
    }
}
