package com.jashanpreet.nexmeet.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.IcebreakerChat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class IcebreakerChatViewModel(
    private val generator: AIIcebreakerGenerator = AIIcebreakerGenerator()
) : ViewModel() {
    private val _icebreaker = MutableStateFlow<IcebreakerChat?>(null)
    val icebreaker: StateFlow<IcebreakerChat?> = _icebreaker

    fun generateIcebreaker(userA: String, userB: String, sharedInterests: List<String>, sharedTraits: List<String>) {
        viewModelScope.launch {
            val result = generator.generateIcebreaker(userA, userB, sharedInterests, sharedTraits)
            _icebreaker.value = result
        }
    }
}

