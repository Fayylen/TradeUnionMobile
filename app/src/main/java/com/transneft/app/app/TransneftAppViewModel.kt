package com.transneft.app.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.transneft.app.feature.auth.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@HiltViewModel
class TransneftAppViewModel @Inject constructor(
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _isAuthorized = MutableStateFlow(false)
    val isAuthorized: StateFlow<Boolean> = _isAuthorized.asStateFlow()

    init {
        authRepository.observeAuthorizationState()
            .onEach { authorized ->
                _isAuthorized.value = authorized
                if (authorized) {
                    validateSession()
                }
            }
            .launchIn(viewModelScope)
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }

    private fun validateSession() {
        viewModelScope.launch {
            authRepository.validateSession()
        }
    }
}
