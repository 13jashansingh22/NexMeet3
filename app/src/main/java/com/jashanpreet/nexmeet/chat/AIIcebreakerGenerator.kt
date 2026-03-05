package com.jashanpreet.nexmeet.chat

import com.jashanpreet.nexmeet.model.IcebreakerChat

class AIIcebreakerGenerator {
    fun generateIcebreaker(
        userA: String,
        userB: String,
        sharedInterests: List<String>,
        sharedTraits: List<String>
    ): IcebreakerChat {
        val starter = if (sharedInterests.isNotEmpty()) {
            "Hey! I saw you also like ${sharedInterests.first()}!"
        } else if (sharedTraits.isNotEmpty()) {
            "Hey! We both seem to be ${sharedTraits.first().lowercase()} types."
        } else {
            "Hi! Excited to connect with you!"
        }
        return IcebreakerChat(
            userA = userA,
            userB = userB,
            starter = starter,
            sharedInterests = sharedInterests,
            sharedTraits = sharedTraits
        )
    }
}

