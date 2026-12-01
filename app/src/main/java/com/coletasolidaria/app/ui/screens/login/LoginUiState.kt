package com.coletasolidaria.app.ui.screens.login

import com.coletasolidaria.app.domain.model.UserType

data class LoginUiState (
    val userType: UserType = UserType.RESIDENT,
    val email: String = "",
    val password:String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isSendingReset: Boolean = false
) {
    val isLoginButtonEnabled: Boolean
        get() = !isLoading

    val subtitle: String
        get() = when (userType) {
            UserType.RESIDENT -> "Acesse sua conta para agendar e acompanhar suas coletas."
            UserType.COLLECTOR -> "Acesse sua conta para ver e aceitar coletas disponíveis."
        }
}
