package com.coletasolidaria.app.ui.screens.resident.pickups

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MessageState
import com.coletasolidaria.app.ui.components.ResidentPickupCard
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResidentPickupsUiState(
    val isLoading: Boolean = true,
    val pickups: List<Pickup> = emptyList(),
    val errorMessage: String? = null
)

class ResidentPickupsViewModel(
    authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResidentPickupsUiState())
    val uiState: StateFlow<ResidentPickupsUiState> = _uiState.asStateFlow()

    init {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Sessão expirada. Entre novamente.") }
        } else {
            viewModelScope.launch {
                pickupRepository.observeResidentPickups(uid)
                    .catch { error ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar suas coletas."))
                        }
                    }
                    .collect { pickups ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = null, pickups = sortForResident(pickups))
                        }
                    }
            }
        }
    }

    /** Coletas em andamento primeiro (da mais próxima), depois o histórico (da mais recente). */
    private fun sortForResident(pickups: List<Pickup>): List<Pickup> {
        val (active, finished) = pickups.partition { it.isActive }
        return active.sortedWith(compareBy<Pickup> { it.date }.thenBy { it.timeSlot.startHour }) +
                finished.sortedWith(compareByDescending<Pickup> { it.date }.thenByDescending { it.createdAt })
    }
}

@Composable
fun ResidentPickupsScreen(
    bottomBar: @Composable () -> Unit,
    onPickupClick: (pickupId: String) -> Unit,
    viewModel: ResidentPickupsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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

            uiState.pickups.isEmpty() -> MessageState(
                icon = Icons.Outlined.Recycling,
                title = "Nenhuma coleta ainda",
                message = "Agende sua primeira coleta pela tela inicial.",
                modifier = Modifier.padding(innerPadding)
            )

            else -> LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(uiState.pickups, key = { it.id }) { pickup ->
                    ResidentPickupCard(
                        pickup = pickup,
                        onClick = { onPickupClick(pickup.id) }
                    )
                }
            }
        }
    }
}
