package com.coletasolidaria.app.ui.screens.signup

import com.coletasolidaria.app.domain.model.MaterialType

sealed interface SignUpFormEvent {
    data class FullNameChanged(val name: String) : SignUpFormEvent
    data class EmailChanged(val email: String) : SignUpFormEvent
    data class PasswordChanged(val password: String) : SignUpFormEvent

    // Morador
    data class AddressChanged(val address: String) : SignUpFormEvent
    data class NeighborhoodChanged(val neighborhood: String) : SignUpFormEvent
    data class ComplementChanged(val complement: String) : SignUpFormEvent

    // Catador
    data class CooperativeChanged(val cooperative: String) : SignUpFormEvent
    data class RegionChanged(val region: String) : SignUpFormEvent
    data class MaterialToggled(val material: MaterialType) : SignUpFormEvent

    data object SignUpClicked : SignUpFormEvent
}
