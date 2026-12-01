package com.coletasolidaria.app.ui.screens.login

import com.coletasolidaria.app.domain.model.UserType

sealed interface LoginFormEvent {
    data class UserTypeChanged(val userType: UserType): LoginFormEvent
    data class EmailChanged(val email: String): LoginFormEvent
    data class PasswordChanged(val password: String): LoginFormEvent
    data object LoginClicked: LoginFormEvent
    data object ForgotPasswordClicked: LoginFormEvent
    data object CreateAccountClicked: LoginFormEvent
}
