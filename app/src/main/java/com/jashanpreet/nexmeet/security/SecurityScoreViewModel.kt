package com.jashanpreet.nexmeet.security

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.SecurityScore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SecurityScoreViewModel(
    private val manager: CyberSecurityScoreManager = CyberSecurityScoreManager()
) : ViewModel() {
    private val _score = MutableStateFlow<SecurityScore?>(null)
    val score: StateFlow<SecurityScore?> = _score

    fun calculateScore(deviceSafety: Int, networkSafety: Int, locationRisk: Int) {
        viewModelScope.launch {
            val result = manager.calculateScore(deviceSafety, networkSafety, locationRisk)
            _score.value = result
        }
    }
}

