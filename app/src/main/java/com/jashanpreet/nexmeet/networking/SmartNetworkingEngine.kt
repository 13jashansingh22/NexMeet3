package com.jashanpreet.nexmeet.networking

import com.jashanpreet.nexmeet.model.UserConnection
import com.jashanpreet.nexmeet.model.PersonalityType

class SmartNetworkingEngine {
    fun suggestConnections(
        user: UserConnection,
        allUsers: List<UserConnection>
    ): List<Pair<UserConnection, Float>> {
        return allUsers.map { other ->
            val score = calculateSimilarity(user, other)
            other to score
        }.sortedByDescending { it.second }
    }

    private fun calculateSimilarity(a: UserConnection, b: UserConnection): Float {
        var score = 0f
        score += a.interests.intersect(b.interests).size * 0.2f
        score += a.skills.intersect(b.skills).size * 0.2f
        if (a.personality == b.personality) score += 0.2f
        if (a.voiceTone == b.voiceTone) score += 0.2f
        score += 1f - kotlin.math.abs(a.behaviorScore - b.behaviorScore)
        return (score / 1.8f) * 100f // 0-100
    }
}

