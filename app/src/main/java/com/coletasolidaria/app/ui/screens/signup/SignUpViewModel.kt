package com.coletasolidaria.app.ui.screens.signup


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.UserProfile
import com.coletasolidaria.app.domain.model.UserType
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.util.Validators
import com.coletasolidaria.app.util.errorOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SignUpViewModel(
    userType: UserType,
    private val authRepository: AuthRepository = FirebaseAuthRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState(userType = userType))
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<SignUpUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: SignUpFormEvent) {
        when (event) {
            is SignUpFormEvent.FullNameChanged -> _uiState.update {
                it.copy(fullName = event.name, fullNameError = null, generalError = null)
            }
            is SignUpFormEvent.EmailChanged -> _uiState.update {
                it.copy(email = event.email, emailError = null, generalError = null)
            }
            is SignUpFormEvent.PasswordChanged -> _uiState.update {
                it.copy(password = event.password, passwordError = null, generalError = null)
            }
            is SignUpFormEvent.AddressChanged -> _uiState.update {
                it.copy(address = event.address, addressError = null)
            }
            is SignUpFormEvent.NeighborhoodChanged -> _uiState.update {
                it.copy(neighborhood = event.neighborhood, neighborhoodError = null)
            }
            is SignUpFormEvent.ComplementChanged -> _uiState.update {
                it.copy(complement = event.complement)
            }
            is SignUpFormEvent.CooperativeChanged -> _uiState.update {
                it.copy(cooperative = event.cooperative)
            }
            is SignUpFormEvent.RegionChanged -> _uiState.update {
                it.copy(region = event.region, regionError = null)
            }
            is SignUpFormEvent.MaterialToggled -> _uiState.update {
                val materials = if (event.material in it.materials) {
                    it.materials - event.material
                } else {
                    it.materials + event.material
                }
                it.copy(materials = materials, materialsError = null)
            }
            SignUpFormEvent.SignUpClicked -> onSignUpClicked()
        }
    }

    private fun onSignUpClicked() {
        val state = _uiState.value

        val nameError = Validators.validateFullName(state.fullName).errorOrNull
        val emailError = Validators.validateEmail(state.email).errorOrNull
        val passwordError = Validators.validatePassword(state.password).errorOrNull

        var addressError: String? = null
        var neighborhoodError: String? = null
        var regionError: String? = null
        var materialsError: String? = null

        if (state.isResident) {
            addressError = Validators.validateAddress(state.address).errorOrNull
            neighborhoodError = Validators.validateRequired(state.neighborhood, "Informe o bairro").errorOrNull
        } else {
            regionError = Validators.validateRequired(state.region, "Informe sua região de atuação").errorOrNull
            if (state.materials.isEmpty()) materialsError = "Selecione ao menos um material"
        }

        val errors = listOf(
            nameError, emailError, passwordError, addressError, neighborhoodError,
            regionError, materialsError
        )
        if (errors.any { it != null }) {
            _uiState.update {
                it.copy(
                    fullNameError = nameError,
                    emailError = emailError,
                    passwordError = passwordError,
                    addressError = addressError,
                    neighborhoodError = neighborhoodError,
                    regionError = regionError,
                    materialsError = materialsError
                )
            }
            return
        }

        performSignUp(state)
    }

    private fun performSignUp(state: SignUpUiState) {
        val profile = UserProfile(
            name = state.fullName.trim(),
            email = state.email.trim(),
            type = state.userType,
            address = if (state.isResident) state.address.trim() else "",
            neighborhood = if (state.isResident) state.neighborhood.trim() else "",
            complement = if (state.isResident) state.complement.trim() else "",
            cooperative = if (state.isResident) "" else state.cooperative.trim(),
            region = if (state.isResident) "" else state.region.trim(),
            materials = if (state.isResident) emptyList() else MaterialType.entries.filter { it in state.materials }
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val saved = authRepository.signUp(password = state.password, profile = profile)
                _uiEvent.send(SignUpUiEvent.NavigateToHome(saved.type))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, generalError = e.userMessage()) }
            }
        }
    }
}
