package com.jashanpreet.nexmeet.voice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.VoiceProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class VoiceProfileViewModel(
    private val detector: VoiceEmotionDetector = VoiceEmotionDetector(),
    private val recommender: VoiceFriendRecommendation = VoiceFriendRecommendation()
) : ViewModel() {
    private val _profile = MutableStateFlow<VoiceProfile?>(null)
    val profile: StateFlow<VoiceProfile?> = _profile

    private val _suggestedFriends = MutableStateFlow<List<Pair<VoiceProfile, Float>>>(emptyList())
    val suggestedFriends: StateFlow<List<Pair<VoiceProfile, Float>>> = _suggestedFriends

    fun processVoice(userId: String, audioData: ByteArray, allProfiles: List<VoiceProfile>) {
        viewModelScope.launch {
            val profile = detector.createVoiceProfile(userId, audioData)
            _profile.value = profile
            // TODO: Save profile to Firebase
            val friends = recommender.suggestFriends(profile, allProfiles)
            _suggestedFriends.value = friends
        }
    }
}

