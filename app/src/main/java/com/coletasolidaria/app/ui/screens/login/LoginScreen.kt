package com.coletasolidaria.app.ui.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.UserType
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTextField
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.ErrorBanner
import com.coletasolidaria.app.ui.components.UserTypeDropdown
import com.coletasolidaria.app.ui.theme.ColetaSolidariaDimens

@Composable
fun LoginScreen(
    onNavigateToHome: (UserType) -> Unit,
    onNavigateToSignUp: (UserType) -> Unit,
    viewModel: LoginViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is LoginUiEvent.NavigateToHome -> onNavigateToHome(event.userType)
                is LoginUiEvent.NavigateToSignUp -> onNavigateToSignUp(event.userType)
                is LoginUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Entrar") },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LoginContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun LoginContent(
    uiState: LoginUiState,
    onEvent: (LoginFormEvent) -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ColetaSolidariaDimens.MarginMobile, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(ColetaSolidariaDimens.StackMd)
    ) {
        Text(
            text = "Bem-vindo de volta!",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = uiState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        UserTypeDropdown(
            selected = uiState.userType,
            onSelected = { onEvent(LoginFormEvent.UserTypeChanged(it)) },
            enabled = !uiState.isLoading
        )

        ColetaSolidariaTextField(
            value = uiState.email,
            onValueChange = { onEvent(LoginFormEvent.EmailChanged(it)) },
            label = "E-mail",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            isError = uiState.emailError != null,
            errorMessage = uiState.emailError,
            enabled = !uiState.isLoading
        )

        ColetaSolidariaTextField(
            value = uiState.password,
            onValueChange = { onEvent(LoginFormEvent.PasswordChanged(it)) },
            label = "Senha",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            keyboardType = KeyboardType.Password,
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError,
            enabled = !uiState.isLoading
        )

        if (uiState.generalError != null) {
            ErrorBanner(message = uiState.generalError)
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.CenterEnd
        ) {
            TextButton(
                onClick = { onEvent(LoginFormEvent.ForgotPasswordClicked) },
                enabled = !uiState.isLoading && !uiState.isSendingReset
            ) {
                Text("Esqueci minha senha")
            }
        }

        Spacer(modifier = Modifier.height(ColetaSolidariaDimens.StackLg))

        ColetaSolidariaPrimaryButton(
            text = "Entrar",
            onClick = { onEvent(LoginFormEvent.LoginClicked) },
            enabled = uiState.isLoginButtonEnabled,
            isLoading = uiState.isLoading
        )

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(
                onClick = { onEvent(LoginFormEvent.CreateAccountClicked) },
                enabled = !uiState.isLoading
            ) {
                Text(
                    text = buildAnnotatedString {
                        append("Não tem conta? ")
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        ) {
                            append("Cadastre-se")
                        }
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
