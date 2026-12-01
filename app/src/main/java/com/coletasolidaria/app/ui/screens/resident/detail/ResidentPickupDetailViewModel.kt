package com.coletasolidaria.app.ui.screens.resident.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResidentPickupDetailUiState(
    val isLoading: Boolean = true,
    val pickup: Pickup? = null,
    val errorMessage: String? = null,
    val showCancelDialog: Boolean = false,
    val isCancelling: Boolean = false
)

sealed interface ResidentPickupDetailUiEvent {
    data object Cancelled : ResidentPickupDetailUiEvent
    data class ShowMessage(val message: String) : ResidentPickupDetailUiEvent
}

class ResidentPickupDetailViewModel(
    private val pickupId: String,
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResidentPickupDetailUiState())
    val uiState: StateFlow<ResidentPickupDetailUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ResidentPickupDetailUiEvent>(Channel.BUFFERED)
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
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            pickup = pickup,
                            errorMessage = if (pickup == null) "Coleta não encontrada." else null,
                            // Se a coleta deixou de estar pendente, fecha o diálogo.
                            showCancelDialog = it.showCancelDialog && pickup?.canBeCancelled == true
                        )
                    }
                }
        }
    }

    fun onCancelClicked() {
        if (_uiState.value.pickup?.canBeCancelled == true) {
            _uiState.update { it.copy(showCancelDialog = true) }
        }
    }

    fun onDismissCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = false) }
    }

    fun onConfirmCancel() {
        val uid = authRepository.currentUserId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(showCancelDialog = false, isCancelling = true) }
            try {
                pickupRepository.cancelPickup(pickupId = pickupId, residentId = uid)
                _uiEvent.send(ResidentPickupDetailUiEvent.Cancelled)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiEvent.send(ResidentPickupDetailUiEvent.ShowMessage(e.userMessage("Não foi possível cancelar a coleta.")))
            } finally {
                _uiState.update { it.copy(isCancelling = false) }
            }
        }
    }
}
