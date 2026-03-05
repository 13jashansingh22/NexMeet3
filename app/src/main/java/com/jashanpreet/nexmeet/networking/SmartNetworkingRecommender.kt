package com.jashanpreet.nexmeet.networking

import com.jashanpreet.nexmeet.model.UserConnection
import com.jashanpreet.nexmeet.model.PersonalityType

class SmartNetworkingRecommender {
    fun suggestConnections(
        user: UserConnection,
        allUsers: List<UserConnection>,
        mutualCommunities: Map<String, List<String>> // userId -> communities
    ): List<Pair<UserConnection, Float>> {
        return allUsers.map { other ->
            val score = calculateSimilarity(user, other, mutualCommunities)
            other to score
        }.sortedByDescending { it.second }
    }

    private fun calculateSimilarity(
        a: UserConnection,
        b: UserConnection,
        mutualCommunities: Map<String, List<String>>
    ): Float {
        var score = 0f
        score += a.interests.intersect(b.interests).size * 0.2f
        score += a.skills.intersect(b.skills).size * 0.2f
        if (a.personality == b.personality) score += 0.2f
        if (a.voiceTone == b.voiceTone) score += 0.1f
        score += 1f - kotlin.math.abs(a.behaviorScore - b.behaviorScore)
        val aComms = mutualCommunities[a.userId] ?: emptyList()
        val bComms = mutualCommunities[b.userId] ?: emptyList()
        score += aComms.intersect(bComms).size * 0.1f
        return (score / 2f) * 100f // 0-100
    }
}

