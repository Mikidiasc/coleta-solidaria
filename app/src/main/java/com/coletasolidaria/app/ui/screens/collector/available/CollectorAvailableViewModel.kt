package com.coletasolidaria.app.ui.screens.collector.available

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
import java.time.LocalDate

data class CollectorAvailableUiState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val pickups: List<Pickup> = emptyList(),
    val acceptingId: String? = null,
    val errorMessage: String? = null
)

sealed interface CollectorAvailableUiEvent {
    data object Accepted : CollectorAvailableUiEvent
    data class ShowMessage(val message: String) : CollectorAvailableUiEvent
}

class CollectorAvailableViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectorAvailableUiState())
    val uiState: StateFlow<CollectorAvailableUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CollectorAvailableUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        viewModelScope.launch {
            try {
                val profile = authRepository.getCurrentProfile()
                _uiState.update { it.copy(firstName = profile?.firstName.orEmpty()) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nome é só para a saudação.
            }
        }
        viewModelScope.launch {
            pickupRepository.observeAvailablePickups()
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar as coletas."))
                    }
                }
                .collect { pickups ->
                    val today = LocalDate.now()
                    val upcoming = pickups
                        .filter { !it.date.isBefore(today) }
                        .sortedWith(compareBy<Pickup> { it.date }.thenBy { it.timeSlot.startHour })
                    _uiState.update { it.copy(isLoading = false, errorMessage = null, pickups = upcoming) }
                }
        }
    }

    fun onAcceptClicked(pickupId: String) {
        if (_uiState.value.acceptingId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(acceptingId = pickupId) }
            try {
                val uid = authRepository.currentUserId
                val profile = authRepository.getCurrentProfile()
                if (uid == null || profile == null) {
                    _uiEvent.send(CollectorAvailableUiEvent.ShowMessage("Sessão expirada. Entre novamente."))
                    return@launch
                }
                pickupRepository.acceptPickup(pickupId, collectorId = uid, collectorName = profile.name)
                _uiEvent.send(CollectorAvailableUiEvent.Accepted)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiEvent.send(CollectorAvailableUiEvent.ShowMessage(e.userMessage("Não foi possível aceitar a coleta.")))
            } finally {
                _uiState.update { it.copy(acceptingId = null) }
            }
        }
    }

    fun logout() {
        authRepository.signOut()
    }
}
