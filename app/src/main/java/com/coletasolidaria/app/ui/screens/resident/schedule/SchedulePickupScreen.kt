package com.coletasolidaria.app.ui.screens.resident.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.Gamification
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.TimeSlot
import com.coletasolidaria.app.ui.components.BottomActionBar
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTextField
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.ErrorBanner
import com.coletasolidaria.app.ui.components.InfoBanner
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.ui.components.SelectableChip
import com.coletasolidaria.app.util.DateFormatter
import com.coletasolidaria.app.util.DayMonthVisualTransformation

@Composable
fun SchedulePickupScreen(
    onNavigateBack: () -> Unit,
    onScheduled: (pickupId: String) -> Unit,
    viewModel: SchedulePickupViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is ScheduleUiEvent.Scheduled -> onScheduled(event.pickupId)
            }
        }
    }

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Agendar coleta", onBack = onNavigateBack) },
        bottomBar = {
            BottomActionBar {
                ColetaSolidariaPrimaryButton(
                    text = "Confirmar agendamento",
                    onClick = { viewModel.onEvent(ScheduleFormEvent.ConfirmClicked) },
                    isLoading = uiState.isLoading
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        ScheduleContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ScheduleContent(
    uiState: SchedulePickupUiState,
    onEvent: (ScheduleFormEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val enabled = !uiState.isLoading
    val dateTransformation = remember { DayMonthVisualTransformation() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionTitle(text = "Endereço da coleta")
        ColetaSolidariaTextField(
            value = uiState.address,
            onValueChange = { onEvent(ScheduleFormEvent.AddressChanged(it)) },
            label = "Endereço (rua e número)",
            capitalization = KeyboardCapitalization.Words,
            isError = uiState.addressError != null,
            errorMessage = uiState.addressError,
            enabled = enabled
        )
        ColetaSolidariaTextField(
            value = uiState.neighborhood,
            onValueChange = { onEvent(ScheduleFormEvent.NeighborhoodChanged(it)) },
            label = "Bairro",
            capitalization = KeyboardCapitalization.Words,
            isError = uiState.neighborhoodError != null,
            errorMessage = uiState.neighborhoodError,
            enabled = enabled
        )
        ColetaSolidariaTextField(
            value = uiState.complement,
            onValueChange = { onEvent(ScheduleFormEvent.ComplementChanged(it)) },
            label = "Complemento (opcional)",
            enabled = enabled
        )

        SectionTitle(text = "Data", modifier = Modifier.padding(top = 4.dp))
        ColetaSolidariaTextField(
            value = uiState.dateDigits,
            onValueChange = { onEvent(ScheduleFormEvent.DateChanged(it)) },
            label = "Dia e mês (dd/mm)",
            placeholder = "dd/mm",
            leadingIcon = Icons.Outlined.CalendarMonth,
            keyboardType = KeyboardType.Number,
            visualTransformation = dateTransformation,
            isError = uiState.dateError != null,
            errorMessage = uiState.dateError,
            supportingText = uiState.resolvedDate?.let { DateFormatter.longDate(it) },
            enabled = enabled
        )

        SectionTitle(text = "Horário preferido", modifier = Modifier.padding(top = 4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TimeSlot.entries.forEach { slot ->
                SelectableChip(
                    label = slot.label,
                    selected = uiState.timeSlot == slot,
                    onClick = { onEvent(ScheduleFormEvent.TimeSlotSelected(slot)) },
                    enabled = enabled
                )
            }
        }
        uiState.timeSlotError?.let { FieldError(it) }

        SectionTitle(text = "Tipos de material", modifier = Modifier.padding(top = 4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MaterialType.entries.forEach { material ->
                SelectableChip(
                    label = material.label,
                    selected = material in uiState.materials,
                    onClick = { onEvent(ScheduleFormEvent.MaterialToggled(material)) },
                    enabled = enabled
                )
            }
        }
        uiState.materialsError?.let { FieldError(it) }

        InfoBanner(
            icon = Icons.Outlined.Info,
            message = "Você ganha +${Gamification.POINTS_PER_COMPLETED_PICKUP} pts quando a coleta for concluída."
        )

        uiState.generalError?.let { ErrorBanner(message = it) }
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
