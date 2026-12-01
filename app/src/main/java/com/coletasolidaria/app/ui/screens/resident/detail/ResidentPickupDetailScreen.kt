package com.coletasolidaria.app.ui.screens.resident.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.Gamification
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.BottomActionBar
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.InfoRow
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MessageState
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.ui.components.StatusChip
import com.coletasolidaria.app.ui.theme.OnPendingContainer
import com.coletasolidaria.app.ui.theme.PendingContainer
import com.coletasolidaria.app.util.DateFormatter
import com.coletasolidaria.app.util.NumberFormatter

@Composable
fun ResidentPickupDetailScreen(
    pickupId: String,
    onNavigateBack: () -> Unit,
    viewModel: ResidentPickupDetailViewModel = viewModel(key = "resident-detail-$pickupId") {
        ResidentPickupDetailViewModel(pickupId)
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                ResidentPickupDetailUiEvent.Cancelled -> onNavigateBack()
                is ResidentPickupDetailUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val pickup = uiState.pickup

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Detalhes da coleta", onBack = onNavigateBack) },
        bottomBar = {
            if (pickup != null && pickup.canBeCancelled) {
                BottomActionBar {
                    ColetaSolidariaPrimaryButton(
                        text = "Cancelar coleta",
                        onClick = viewModel::onCancelClicked,
                        isLoading = uiState.isCancelling,
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        when {
            uiState.isLoading -> LoadingState(modifier = Modifier.padding(innerPadding))
            pickup == null -> MessageState(
                icon = Icons.Outlined.SearchOff,
                title = uiState.errorMessage ?: "Coleta não encontrada.",
                modifier = Modifier.padding(innerPadding)
            )
            else -> PickupDetailContent(
                pickup = pickup,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }

    if (uiState.showCancelDialog && pickup != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissCancelDialog,
            icon = {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Cancelar esta coleta?") },
            text = {
                Text(
                    "A solicitação de ${DateFormatter.dayMonth(pickup.date)} (${pickup.materialsLabel}) " +
                            "será cancelada e deixará de aparecer para os catadores."
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::onConfirmCancel) {
                    Text("Sim, cancelar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissCancelDialog) {
                    Text("Voltar")
                }
            }
        )
    }
}

@Composable
private fun PickupDetailContent(pickup: Pickup, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppCard(containerColor = MaterialTheme.colorScheme.surfaceContainerLow, spacing = 8.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Solicitação ${pickup.displayCode}",
                    style = MaterialTheme.typography.titleMedium
                )
                StatusChip(status = pickup.status)
            }
            Text(
                text = statusDescription(pickup),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        SectionTitle(text = "Acompanhamento")
        Timeline(steps = buildTimeline(pickup))

        SectionTitle(text = "Informações")
        AppCard {
            InfoRow(label = "Data", value = DateFormatter.shortDate(pickup.date))
            InfoRow(label = "Horário", value = pickup.timeSlot.label)
            InfoRow(label = "Endereço", value = pickup.fullAddress)
            if (pickup.complement.isNotBlank()) {
                InfoRow(label = "Complemento", value = pickup.complement)
            }
            InfoRow(label = "Materiais", value = pickup.materialsLabel)
            if (pickup.status == PickupStatus.COMPLETED) {
                InfoRow(label = "Peso coletado", value = NumberFormatter.kg(pickup.totalWeightKg))
            }
        }

        if (pickup.canBeCancelled) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Apenas coletas pendentes podem ser canceladas.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun statusDescription(pickup: Pickup): String = when (pickup.status) {
    PickupStatus.PENDING -> "Aguardando um catador da região aceitar sua solicitação."
    PickupStatus.ACCEPTED ->
        "${pickup.collectorName ?: "Um catador"} aceitou e fará a coleta no dia e horário combinados."
    PickupStatus.COMPLETED ->
        "Coleta concluída! Você ganhou +${Gamification.POINTS_PER_COMPLETED_PICKUP} pontos."
    PickupStatus.CANCELLED -> "Esta solicitação foi cancelada."
}

// ---------------- Linha do tempo ----------------

private enum class StepState { DONE, CURRENT, UPCOMING, CANCELLED }

private data class TimelineStep(val title: String, val subtitle: String, val state: StepState)

private fun buildTimeline(pickup: Pickup): List<TimelineStep> = buildList {
    add(TimelineStep("Solicitada", DateFormatter.dateTime(pickup.createdAt), StepState.DONE))
    val acceptedTitle = "Aceita por ${pickup.collectorName ?: "um catador"}"
    val acceptedSubtitle = pickup.acceptedAt?.let { DateFormatter.dateTime(it) }.orEmpty()
    when (pickup.status) {
        PickupStatus.PENDING -> {
            add(TimelineStep("Aceita por um catador", "Aguardando", StepState.CURRENT))
            add(
                TimelineStep(
                    "Coleta concluída",
                    "Você ganha +${Gamification.POINTS_PER_COMPLETED_PICKUP} pts",
                    StepState.UPCOMING
                )
            )
        }
        PickupStatus.ACCEPTED -> {
            add(TimelineStep(acceptedTitle, acceptedSubtitle, StepState.DONE))
            add(
                TimelineStep(
                    "Coleta concluída",
                    "Prevista para ${DateFormatter.dateWithSlot(pickup.date, pickup.timeSlot)}",
                    StepState.CURRENT
                )
            )
        }
        PickupStatus.COMPLETED -> {
            add(TimelineStep(acceptedTitle, acceptedSubtitle, StepState.DONE))
            val completedSubtitle = listOfNotNull(
                pickup.completedAt?.let { DateFormatter.dateTime(it) },
                pickup.totalWeightKg.takeIf { it > 0 }?.let { NumberFormatter.kg(it) }
            ).joinToString(" · ")
            add(TimelineStep("Coleta concluída", completedSubtitle, StepState.DONE))
        }
        PickupStatus.CANCELLED -> {
            add(
                TimelineStep(
                    "Cancelada",
                    pickup.cancelledAt?.let { DateFormatter.dateTime(it) }.orEmpty(),
                    StepState.CANCELLED
                )
            )
        }
    }
}

@Composable
private fun Timeline(steps: List<TimelineStep>) {
    Column {
        steps.forEachIndexed { index, step ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    StepMarker(state = step.state)
                    if (index < steps.lastIndex) {
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(24.dp)
                                .background(
                                    if (step.state == StepState.DONE) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant
                                )
                        )
                    }
                }
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (step.state == StepState.UPCOMING) {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                    if (step.subtitle.isNotBlank()) {
                        Text(
                            text = step.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepMarker(state: StepState) {
    val (container, content, icon) = when (state) {
        StepState.DONE -> Triple(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary, Icons.Filled.Check)
        StepState.CURRENT -> Triple(PendingContainer, OnPendingContainer, Icons.Outlined.Schedule)
        StepState.UPCOMING -> Triple(MaterialTheme.colorScheme.surfaceContainerHigh, Color.Transparent, null)
        StepState.CANCELLED -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, Icons.Filled.Close)
    }
    MarkerCircle(container = container, content = content, icon = icon)
}

@Composable
private fun MarkerCircle(container: Color, content: Color, icon: ImageVector?) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(imageVector = icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        }
    }
}
