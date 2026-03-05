package com.jashanpreet.nexmeet.model

data class IcebreakerChat(
    val userA: String,
    val userB: String,
    val starter: String,
    val sharedInterests: List<String>,
    val sharedTraits: List<String>
)

