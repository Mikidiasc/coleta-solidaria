package com.coletasolidaria.app.ui.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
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

class LoginViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository()
): ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<LoginUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    fun onEvent(event: LoginFormEvent) {
        when(event){
            is LoginFormEvent.UserTypeChanged -> _uiState.update {
                it.copy(userType = event.userType, generalError = null)
            }
            is LoginFormEvent.EmailChanged -> _uiState.update {
                it.copy(email = event.email, emailError = null, generalError = null)
            }
            is LoginFormEvent.PasswordChanged -> _uiState.update {
                it.copy(password = event.password, passwordError = null, generalError = null)
            }
            LoginFormEvent.LoginClicked -> onLoginClicked()
            LoginFormEvent.ForgotPasswordClicked -> onForgotPasswordClicked()
            LoginFormEvent.CreateAccountClicked -> viewModelScope.launch {
                _uiEvent.send(LoginUiEvent.NavigateToSignUp(_uiState.value.userType))
            }
        }
    }

    private fun onLoginClicked() {
        val state = _uiState.value
        val emailError = Validators.validateEmail(state.email).errorOrNull
        val passwordError = Validators.validatePassword(state.password).errorOrNull

        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        performLogin()
    }

    private fun performLogin() {
        val state = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val profile = authRepository.signIn(state.email, state.password)

                // O tipo escolhido no login precisa bater com o tipo da conta.
                if (profile.type != state.userType) {
                    authRepository.signOut()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = "Esta conta está cadastrada como ${profile.type.label}. " +
                                    "Selecione \"${profile.type.label}\" em Tipo de usuário."
                        )
                    }
                    return@launch
                }

                // isLoading continua true até a navegação, para evitar clique duplo.
                _uiEvent.send(LoginUiEvent.NavigateToHome(profile.type))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, generalError = e.userMessage()) }
            }
        }
    }

    private fun onForgotPasswordClicked() {
        val email = _uiState.value.email
        if (Validators.validateEmail(email).errorOrNull != null) {
            _uiState.update { it.copy(emailError = "Informe seu e-mail para recuperar a senha") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingReset = true) }
            try {
                authRepository.sendPasswordReset(email)
                _uiEvent.send(LoginUiEvent.ShowMessage("Enviamos um link de redefinição para ${email.trim()}."))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiEvent.send(LoginUiEvent.ShowMessage(e.userMessage()))
            } finally {
                _uiState.update { it.copy(isSendingReset = false) }
            }
        }
    }
}
