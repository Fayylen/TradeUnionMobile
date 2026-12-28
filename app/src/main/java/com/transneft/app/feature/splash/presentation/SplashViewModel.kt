package com.transneft.app.feature.splash.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SplashViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        observeSplashTimeout()
    }

    private fun observeSplashTimeout() {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MILLIS)
            _uiState.value = _uiState.value.copy(isReadyToNavigate = true)
        }
    }

    private companion object {
        const val SPLASH_DURATION_MILLIS = 4_500L
    }
}
