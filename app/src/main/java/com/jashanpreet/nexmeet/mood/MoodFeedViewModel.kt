package com.jashanpreet.nexmeet.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.MoodType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class MoodFeedViewModel(
    private val detector: AIMoodDetector = AIMoodDetector()
) : ViewModel() {
    private val _mood = MutableStateFlow<MoodType>(MoodType.CALM)
    val mood: StateFlow<MoodType> = _mood

    fun detectMood(voiceTone: String, typingSpeed: Float, hourOfDay: Int) {
        viewModelScope.launch {
            val result = detector.detectMood(voiceTone, typingSpeed, hourOfDay)
            _mood.value = result
        }
    }
}

