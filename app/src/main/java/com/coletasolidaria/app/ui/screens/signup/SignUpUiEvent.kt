package com.coletasolidaria.app.ui.screens.signup

import com.coletasolidaria.app.domain.model.UserType

sealed interface SignUpUiEvent {
    data class NavigateToHome(val userType: UserType) : SignUpUiEvent
}
