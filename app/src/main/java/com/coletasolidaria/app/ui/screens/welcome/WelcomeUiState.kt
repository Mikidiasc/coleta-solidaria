package com.coletasolidaria.app.ui.screens.welcome

import com.coletasolidaria.app.domain.model.UserType

sealed interface WelcomeUiState {
    data object Loading : WelcomeUiState
    data object NavigateToLogin : WelcomeUiState
    data class NavigateToHome(val userType: UserType) : WelcomeUiState
}
