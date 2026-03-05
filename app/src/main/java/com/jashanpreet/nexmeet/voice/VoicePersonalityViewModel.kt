package com.jashanpreet.nexmeet.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.VoiceProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoicePersonalityViewModel(
    private val analyzer: VoicePersonalityAnalyzer = VoicePersonalityAnalyzer()
) : ViewModel() {
    private val _profile = MutableStateFlow<VoiceProfile?>(null)
    val profile: StateFlow<VoiceProfile?> = _profile

    private val _suggestedFriends = MutableStateFlow<List<Pair<VoiceProfile, Float>>>(emptyList())
    val suggestedFriends: StateFlow<List<Pair<VoiceProfile, Float>>> = _suggestedFriends

    fun analyzeAndSaveVoice(audioData: ByteArray, allProfiles: List<VoiceProfile>) {
        viewModelScope.launch {
            val result = analyzer.analyzeVoice(audioData)
            _profile.value = result
            // TODO: Save to Firebase
            val matches = analyzer.matchProfiles(result, allProfiles)
            _suggestedFriends.value = matches
        }
    }
}

