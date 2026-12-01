package com.coletasolidaria.app.ui.screens.welcome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Tela de abertura: se já existe uma sessão, abre direto a tela inicial do
 * tipo de usuário (morador ou catador); senão, vai para o login.
 */
class WelcomeViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<WelcomeUiState>(WelcomeUiState.Loading)
    val uiState: StateFlow<WelcomeUiState> = _uiState.asStateFlow()

    init {
        startWelcomeFlow()
    }

    private fun startWelcomeFlow() {
        viewModelScope.launch {
            val minDisplayTime = launch { delay(MIN_DISPLAY_TIME_MS) }
            val destination = resolveDestination()
            minDisplayTime.join()
            _uiState.value = destination
        }
    }

    private suspend fun resolveDestination(): WelcomeUiState {
        if (authRepository.currentUserId == null) return WelcomeUiState.NavigateToLogin
        return try {
            val profile = withTimeoutOrNull(PROFILE_TIMEOUT_MS) { authRepository.getCurrentProfile() }
            if (profile != null) {
                WelcomeUiState.NavigateToHome(profile.type)
            } else {
                authRepository.signOut()
                WelcomeUiState.NavigateToLogin
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            WelcomeUiState.NavigateToLogin
        }
    }

    companion object {
        private const val MIN_DISPLAY_TIME_MS = 1_200L
        private const val PROFILE_TIMEOUT_MS = 6_000L
    }
}
