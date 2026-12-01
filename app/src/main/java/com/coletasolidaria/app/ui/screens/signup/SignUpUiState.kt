package com.coletasolidaria.app.ui.screens.signup

import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.UserType

data class SignUpUiState(
    val userType: UserType,
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    // Morador
    val address: String = "",
    val neighborhood: String = "",
    val complement: String = "",
    // Catador
    val cooperative: String = "",
    val region: String = "",
    val materials: Set<MaterialType> = emptySet(),
    // Erros
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val addressError: String? = null,
    val neighborhoodError: String? = null,
    val regionError: String? = null,
    val materialsError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
) {
    val isResident: Boolean
        get() = userType == UserType.RESIDENT

    val title: String
        get() = if (isResident) "Cadastro de morador" else "Cadastro de catador"

    val subtitle: String
        get() = if (isResident) {
            "Crie sua conta para agendar coletas no seu endereço."
        } else {
            "Crie sua conta para ver as coletas disponíveis em Fortaleza."
        }

    val isSignUpButtonEnabled: Boolean
        get() = !isLoading
}
