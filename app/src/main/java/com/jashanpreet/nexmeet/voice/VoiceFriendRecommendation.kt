package com.jashanpreet.nexmeet.voice

import com.jashanpreet.nexmeet.model.VoiceProfile

class VoiceFriendRecommendation(private val detector: VoiceEmotionDetector = VoiceEmotionDetector()) {
    fun suggestFriends(
        userProfile: VoiceProfile,
        allProfiles: List<VoiceProfile>
    ): List<Pair<VoiceProfile, Float>> {
        return allProfiles.map { other ->
            val score = detector.similarityScore(userProfile, other)
            other to score
        }.filter { it.second > 60f } // Only show high similarity
         .sortedByDescending { it.second }
    }
}

