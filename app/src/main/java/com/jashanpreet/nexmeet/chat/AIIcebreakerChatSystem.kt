package com.jashanpreet.nexmeet.chat

import com.jashanpreet.nexmeet.model.IcebreakerChat

class AIIcebreakerChatSystem {
    fun generateIcebreaker(
        userA: String,
        userB: String,
        sharedInterests: List<String>,
        sharedTraits: List<String>,
        recentActivities: List<String>
    ): IcebreakerChat {
        val interestPart = if (sharedInterests.isNotEmpty()) {
            "You both like ${sharedInterests.joinToString(", ")}."
        } else ""
        val traitPart = if (sharedTraits.isNotEmpty()) {
            "Both of you are ${sharedTraits.joinToString(", ")}."
        } else ""
        val activityPart = if (recentActivities.isNotEmpty()) {
            "Ask about their latest: ${recentActivities.first()}"
        } else ""
        val starter = listOf(interestPart, traitPart, activityPart)
            .filter { it.isNotBlank() }
            .joinToString(" ")
        return IcebreakerChat(
            userA = userA,
            userB = userB,
            starter = starter,
            sharedInterests = sharedInterests,
            sharedTraits = sharedTraits
        )
    }
}

