package com.coletasolidaria.app.ui.screens.collector.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.domain.model.shortPersonName
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.BottomActionBar
import com.coletasolidaria.app.ui.components.ColetaSolidariaPrimaryButton
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.InfoBanner
import com.coletasolidaria.app.ui.components.InfoRow
import com.coletasolidaria.app.ui.components.InitialsAvatar
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MapPlaceholder
import com.coletasolidaria.app.ui.components.MessageState
import com.coletasolidaria.app.ui.components.StatusChip
import com.coletasolidaria.app.util.DateFormatter
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectorRequestDetailUiState(
    val isLoading: Boolean = true,
    val pickup: Pickup? = null,
    val currentUserId: String? = null,
    val isAccepting: Boolean = false,
    val errorMessage: String? = null
) {
    val acceptedByMe: Boolean
        get() = pickup?.collectorId != null && pickup.collectorId == currentUserId
}

sealed interface CollectorRequestDetailUiEvent {
    data object Accepted : CollectorRequestDetailUiEvent
    data class ShowMessage(val message: String) : CollectorRequestDetailUiEvent
}

class CollectorRequestDetailViewModel(
    private val pickupId: String,
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectorRequestDetailUiState(currentUserId = authRepository.currentUserId))
    val uiState: StateFlow<CollectorRequestDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CollectorRequestDetailUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
            pickupRepository.observePickup(pickupId)
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar a coleta."))
                    }
                }
                .collect { pickup ->
                    _uiState.update { it.copy(isLoading = false, pickup = pickup) }
                }
        }
    }

    fun onAcceptClicked() {
        if (_uiState.value.isAccepting) return
        viewModelScope.launch {
            _uiState.update { it.copy(isAccepting = true) }
            try {
                val uid = authRepository.currentUserId
                val profile = authRepository.getCurrentProfile()
                if (uid == null || profile == null) {
                    _uiEvent.send(CollectorRequestDetailUiEvent.ShowMessage("Sessão expirada. Entre novamente."))
                    return@launch
                }
                pickupRepository.acceptPickup(pickupId, collectorId = uid, collectorName = profile.name)
                _uiEvent.send(CollectorRequestDetailUiEvent.Accepted)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiEvent.send(CollectorRequestDetailUiEvent.ShowMessage(e.userMessage("Não foi possível aceitar a coleta.")))
            } finally {
                _uiState.update { it.copy(isAccepting = false) }
            }
        }
    }
}

@Composable
fun CollectorRequestDetailScreen(
    pickupId: String,
    onNavigateBack: () -> Unit,
    onAccepted: () -> Unit,
    onGoToMyPickups: () -> Unit,
    viewModel: CollectorRequestDetailViewModel = viewModel(key = "collector-detail-$pickupId") {
        CollectorRequestDetailViewModel(pickupId)
    }
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CollectorRequestDetailUiEvent.Accepted -> onAccepted()
                is CollectorRequestDetailUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    val pickup = uiState.pickup

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Detalhes da solicitação", onBack = onNavigateBack) },
        bottomBar = {
            if (pickup != null) {
                BottomActionBar {
                    when {
                        pickup.status == PickupStatus.PENDING -> ColetaSolidariaPrimaryButton(
                            text = "Aceitar coleta",
                            onClick = viewModel::onAcceptClicked,
                            isLoading = uiState.isAccepting
                        )
                        uiState.acceptedByMe && pickup.status == PickupStatus.ACCEPTED -> ColetaSolidariaPrimaryButton(
                            text = "Ir para Minhas coletas",
                            onClick = onGoToMyPickups
                        )
                        else -> Text(
                            text = "Esta coleta não está mais disponível.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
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
            else -> RequestDetailContent(pickup = pickup, modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun RequestDetailContent(pickup: Pickup, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MapPlaceholder()

        AppCard {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                InitialsAvatar(
                    name = pickup.residentName,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = shortPersonName(pickup.residentName).ifBlank { "Morador(a)" },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Morador(a) · solicitado em ${DateFormatter.dayMonth(DateFormatter.toLocalDate(pickup.createdAt))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = pickup.status)
            }
        }

        AppCard {
            InfoRow(label = "Data", value = DateFormatter.shortDate(pickup.date))
            InfoRow(label = "Horário", value = pickup.timeSlot.label)
            InfoRow(label = "Endereço", value = pickup.address)
            if (pickup.neighborhood.isNotBlank()) {
                InfoRow(label = "Bairro", value = pickup.neighborhood)
            }
            if (pickup.complement.isNotBlank()) {
                InfoRow(label = "Complemento", value = pickup.complement)
            }
            InfoRow(label = "Materiais", value = pickup.materialsLabel)
        }

        if (pickup.status == PickupStatus.PENDING) {
            InfoBanner(
                icon = Icons.Outlined.Info,
                message = "Ao aceitar, você se compromete a realizar a coleta no endereço e horário indicados."
            )
        }
    }
}
