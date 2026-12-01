package com.coletasolidaria.app.ui.screens.resident.schedule

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.InfoRow
import com.coletasolidaria.app.ui.components.StatusChip
import com.coletasolidaria.app.util.DateFormatter
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

class ScheduleSuccessViewModel(
    pickupId: String,
    pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {
    val pickup: StateFlow<Pickup?> = pickupRepository.observePickup(pickupId)
        .catch { emit(null) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}

@Composable
fun ScheduleSuccessScreen(
    pickupId: String,
    onTrackClick: () -> Unit,
    onBackToHomeClick: () -> Unit,
    viewModel: ScheduleSuccessViewModel = viewModel(key = "success-$pickupId") {
        ScheduleSuccessViewModel(pickupId)
    }
) {
    val pickup by viewModel.pickup.collectAsStateWithLifecycle()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            IconCircle(
                icon = Icons.Filled.Check,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                size = 112.dp,
                iconSize = 56.dp
            )
            Text(
                text = "Coleta agendada!",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Sua solicitação foi enviada aos catadores da região. " +
                        "Avisaremos aqui quando alguém aceitar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            pickup?.let { current ->
                AppCard {
                    InfoRow(label = "Data", value = DateFormatter.shortDate(current.date))
                    InfoRow(label = "Horário", value = current.timeSlot.label)
                    InfoRow(label = "Materiais", value = current.materialsLabel)
                    InfoRow(label = "Status") { StatusChip(status = current.status) }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            ColetaSolidariaPrimaryButton(
                text = "Acompanhar coleta",
                onClick = onTrackClick
            )
            TextButton(
                onClick = onBackToHomeClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Voltar ao início")
            }
        }
    }
}
