package com.coletasolidaria.app.ui.screens.signup


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.UserType
import com.coletasolidaria.app.ui.components.BottomActionBar
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTextField
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.ErrorBanner
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.ui.components.SelectableChip
import com.coletasolidaria.app.ui.theme.ColetaSolidariaDimens

@Composable
fun SignUpScreen(
    userType: UserType,
    onNavigateBack: () -> Unit,
    onNavigateToHome: (UserType) -> Unit,
    viewModel: SignUpViewModel = viewModel(key = "signup-${userType.name}") { SignUpViewModel(userType) }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is SignUpUiEvent.NavigateToHome -> onNavigateToHome(event.userType)
            }
        }
    }

    Scaffold(
        topBar = {
            ColetaSolidariaTopBar(title = uiState.title, onBack = onNavigateBack)
        },
        bottomBar = {
            BottomActionBar {
                ColetaSolidariaPrimaryButton(
                    text = "Criar conta",
                    onClick = { viewModel.onEvent(SignUpFormEvent.SignUpClicked) },
                    enabled = uiState.isSignUpButtonEnabled,
                    isLoading = uiState.isLoading
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        SignUpContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SignUpContent(
    uiState: SignUpUiState,
    onEvent: (SignUpFormEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val enabled = !uiState.isLoading

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = ColetaSolidariaDimens.MarginMobile, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = uiState.subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        ColetaSolidariaTextField(
            value = uiState.fullName,
            onValueChange = { onEvent(SignUpFormEvent.FullNameChanged(it)) },
            label = "Nome completo",
            capitalization = KeyboardCapitalization.Words,
            isError = uiState.fullNameError != null,
            errorMessage = uiState.fullNameError,
            enabled = enabled
        )
        ColetaSolidariaTextField(
            value = uiState.email,
            onValueChange = { onEvent(SignUpFormEvent.EmailChanged(it)) },
            label = "E-mail",
            keyboardType = KeyboardType.Email,
            isError = uiState.emailError != null,
            errorMessage = uiState.emailError,
            enabled = enabled
        )
        ColetaSolidariaTextField(
            value = uiState.password,
            onValueChange = { onEvent(SignUpFormEvent.PasswordChanged(it)) },
            label = "Senha",
            isPassword = true,
            keyboardType = KeyboardType.Password,
            isError = uiState.passwordError != null,
            errorMessage = uiState.passwordError,
            supportingText = "Mínimo de 6 caracteres",
            enabled = enabled
        )

        if (uiState.isResident) {
            ColetaSolidariaTextField(
                value = uiState.address,
                onValueChange = { onEvent(SignUpFormEvent.AddressChanged(it)) },
                label = "Endereço (rua e número)",
                placeholder = "Rua Monsenhor Bruno, 1100",
                capitalization = KeyboardCapitalization.Words,
                isError = uiState.addressError != null,
                errorMessage = uiState.addressError,
                enabled = enabled
            )
            ColetaSolidariaTextField(
                value = uiState.neighborhood,
                onValueChange = { onEvent(SignUpFormEvent.NeighborhoodChanged(it)) },
                label = "Bairro",
                placeholder = "Aldeota",
                capitalization = KeyboardCapitalization.Words,
                isError = uiState.neighborhoodError != null,
                errorMessage = uiState.neighborhoodError,
                enabled = enabled
            )
            ColetaSolidariaTextField(
                value = uiState.complement,
                onValueChange = { onEvent(SignUpFormEvent.ComplementChanged(it)) },
                label = "Complemento (opcional)",
                placeholder = "Apto 302, Bloco B",
                enabled = enabled
            )
        } else {
            ColetaSolidariaTextField(
                value = uiState.cooperative,
                onValueChange = { onEvent(SignUpFormEvent.CooperativeChanged(it)) },
                label = "Cooperativa (opcional)",
                capitalization = KeyboardCapitalization.Words,
                enabled = enabled
            )
            ColetaSolidariaTextField(
                value = uiState.region,
                onValueChange = { onEvent(SignUpFormEvent.RegionChanged(it)) },
                label = "Região de atuação",
                placeholder = "Fortaleza · Regional II",
                capitalization = KeyboardCapitalization.Words,
                isError = uiState.regionError != null,
                errorMessage = uiState.regionError,
                enabled = enabled
            )

            SectionTitle(text = "Materiais que você recolhe", modifier = Modifier.padding(top = 4.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                MaterialType.entries.forEach { material ->
                    SelectableChip(
                        label = material.label,
                        selected = material in uiState.materials,
                        onClick = { onEvent(SignUpFormEvent.MaterialToggled(material)) },
                        enabled = enabled
                    )
                }
            }
            if (uiState.materialsError != null) {
                FieldError(uiState.materialsError)
            }
        }

        if (uiState.generalError != null) {
            ErrorBanner(message = uiState.generalError)
        }
    }
}

@Composable
private fun FieldError(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.labelMedium,
        modifier = Modifier.padding(start = 4.dp)
    )
}
