package com.jashanpreet.nexmeet.networking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jashanpreet.nexmeet.model.UserConnection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class RecommendedConnectionsViewModel(
    private val engine: SmartNetworkingEngine = SmartNetworkingEngine()
) : ViewModel() {
    private val _connections = MutableStateFlow<List<Pair<UserConnection, Float>>>(emptyList())
    val connections: StateFlow<List<Pair<UserConnection, Float>>> = _connections

    fun suggestConnections(user: UserConnection, allUsers: List<UserConnection>) {
        viewModelScope.launch {
            val result = engine.suggestConnections(user, allUsers)
            _connections.value = result
        }
    }
}

