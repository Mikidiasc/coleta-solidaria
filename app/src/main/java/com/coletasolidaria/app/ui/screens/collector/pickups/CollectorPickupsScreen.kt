package com.coletasolidaria.app.ui.screens.collector.pickups

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.shortPersonName
import com.coletasolidaria.app.ui.components.AddressLine
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.ErrorBanner
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.InitialsAvatar
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MessageState
import com.coletasolidaria.app.ui.components.StatusChip
import com.coletasolidaria.app.util.DateFormatter
import com.coletasolidaria.app.util.NumberFormatter

@Composable
fun CollectorPickupsScreen(
    bottomBar: @Composable () -> Unit,
    onCompleted: () -> Unit,
    viewModel: CollectorPickupsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CollectorPickupsUiEvent.Completed -> onCompleted()
            }
        }
    }

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Minhas coletas") },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        val errorMessage = uiState.errorMessage
        when {
            uiState.isLoading -> LoadingState(modifier = Modifier.padding(innerPadding))

            errorMessage != null -> MessageState(
                icon = Icons.Outlined.CloudOff,
                title = "Algo deu errado",
                message = errorMessage,
                modifier = Modifier.padding(innerPadding)
            )

            else -> {
                val visible = uiState.acceptedPickups
                LazyColumn(
                    modifier = Modifier
                        .padding(innerPadding)
                        .fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (visible.isEmpty()) {
                        item(key = "empty") {
                            MessageState(
                                icon = Icons.Outlined.Inventory2,
                                title = "Nenhuma coleta aceita",
                                message = "Aceite solicitações na aba Disponíveis."
                            )
                        }
                    } else {
                        for ((date, pickupsOfDay) in visible.groupBy { it.date }) {
                            item(key = "header-$date") {
                                Text(
                                    text = DateFormatter.relativeDay(date),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                            items(pickupsOfDay, key = { it.id }) { pickup ->
                                AcceptedPickupCard(
                                    pickup = pickup,
                                    onRegisterClick = { viewModel.onRegisterCompletionClicked(pickup) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.completion?.let { form ->
        CompletionSheet(
            form = form,
            onDismiss = viewModel::onDismissCompletion,
            onWeightChange = viewModel::onWeightChanged,
            onConfirm = viewModel::onConfirmCompletion
        )
    }
}

@Composable
private fun AcceptedPickupCard(
    pickup: Pickup,
    onRegisterClick: () -> Unit
) {
    AppCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.Inventory2,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pickup.materialsLabel,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pickup.timeSlot.label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            StatusChip(status = pickup.status)
        }
        AddressLine(address = pickup.fullAddress)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            InitialsAvatar(
                name = pickup.residentName,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                size = 24.dp
            )
            val residentLine = listOf(shortPersonName(pickup.residentName), pickup.complement)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            Text(
                text = residentLine,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Button(
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Registrar conclusão", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompletionSheet(
    form: CompletionForm,
    onDismiss: () -> Unit,
    onWeightChange: (MaterialType, Double) -> Unit,
    onConfirm: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Registrar conclusão", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "${form.pickup.materialsLabel} · ${form.pickup.address}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = "Peso coletado por material",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            form.pickup.materials.forEach { material ->
                WeightStepperRow(
                    material = material,
                    weightKg = form.weightsKg[material] ?: 0.0,
                    enabled = !form.isSubmitting,
                    onMinus = { onWeightChange(material, -CollectorPickupsViewModel.WEIGHT_STEP_KG) },
                    onPlus = { onWeightChange(material, CollectorPickupsViewModel.WEIGHT_STEP_KG) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total coletado",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = NumberFormatter.kg(form.totalKg),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            form.errorMessage?.let { ErrorBanner(message = it) }

            ColetaSolidariaPrimaryButton(
                text = "Confirmar conclusão",
                onClick = onConfirm,
                isLoading = form.isSubmitting
            )
        }
    }
}

@Composable
private fun WeightStepperRow(
    material: MaterialType,
    weightKg: Double,
    enabled: Boolean,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = material.label,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerLowest,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalIconButton(
                        onClick = onMinus,
                        enabled = enabled && weightKg > 0.0,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Diminuir peso de ${material.label}", modifier = Modifier.size(18.dp))
                    }
                    Text(
                        text = NumberFormatter.kg(weightKg),
                        style = MaterialTheme.typography.labelLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.width(64.dp)
                    )
                    FilledTonalIconButton(
                        onClick = onPlus,
                        enabled = enabled,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Aumentar peso de ${material.label}", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
