package io.dev.gcash_weather_app.ui.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import io.dev.domain.usecases.GetSessionUserIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SessionState {
    data object Loading : SessionState()
    data object LoggedOut : SessionState()
    data object LoggedIn : SessionState()
}

@HiltViewModel
class SessionViewModel @Inject constructor(
    private val getSessionUserId: GetSessionUserIdUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state = _state.asStateFlow()

    fun checkSession() {
        viewModelScope.launch {
            val id = getSessionUserId()
            _state.value = if (id == null) SessionState.LoggedOut else SessionState.LoggedIn
        }
    }
}