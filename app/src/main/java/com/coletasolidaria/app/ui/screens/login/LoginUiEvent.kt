package com.coletasolidaria.app.ui.screens.login

import com.coletasolidaria.app.domain.model.UserType

sealed interface LoginUiEvent {
    data class NavigateToHome(val userType: UserType): LoginUiEvent
    data class NavigateToSignUp(val userType: UserType): LoginUiEvent
    data class ShowMessage(val message: String): LoginUiEvent
}
