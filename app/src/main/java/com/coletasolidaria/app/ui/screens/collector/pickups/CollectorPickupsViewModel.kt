package com.coletasolidaria.app.ui.screens.collector.pickups

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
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

/** Estado do painel "Registrar conclusão". */
data class CompletionForm(
    val pickup: Pickup,
    val weightsKg: Map<MaterialType, Double>,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val totalKg: Double
        get() = weightsKg.values.sum()
}

data class CollectorPickupsUiState(
    val isLoading: Boolean = true,
    val acceptedPickups: List<Pickup> = emptyList(),
    val completion: CompletionForm? = null,
    val errorMessage: String? = null
)

sealed interface CollectorPickupsUiEvent {
    data object Completed : CollectorPickupsUiEvent
}

class CollectorPickupsViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectorPickupsUiState())
    val uiState: StateFlow<CollectorPickupsUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<CollectorPickupsUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Sessão expirada. Entre novamente.") }
        } else {
            viewModelScope.launch {
                pickupRepository.observeCollectorPickups(uid)
                    .catch { error ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar suas coletas."))
                        }
                    }
                    .collect { pickups ->
                        val accepted = pickups
                            .filter { it.status == PickupStatus.ACCEPTED }
                            .sortedWith(compareBy<Pickup> { it.date }.thenBy { it.timeSlot.startHour })
                        _uiState.update { it.copy(isLoading = false, errorMessage = null, acceptedPickups = accepted) }
                    }
            }
        }
    }

    fun onRegisterCompletionClicked(pickup: Pickup) {
        val initialWeights = pickup.materials.associateWith { DEFAULT_WEIGHT_KG }
        _uiState.update { it.copy(completion = CompletionForm(pickup = pickup, weightsKg = initialWeights)) }
    }

    fun onDismissCompletion() {
        if (_uiState.value.completion?.isSubmitting == true) return
        _uiState.update { it.copy(completion = null) }
    }

    fun onWeightChanged(material: MaterialType, delta: Double) {
        _uiState.update { state ->
            val form = state.completion ?: return@update state
            val current = form.weightsKg[material] ?: 0.0
            val updated = (current + delta).coerceIn(0.0, MAX_WEIGHT_KG)
            state.copy(
                completion = form.copy(
                    weightsKg = form.weightsKg + (material to updated),
                    errorMessage = null
                )
            )
        }
    }

    fun onConfirmCompletion() {
        val form = _uiState.value.completion ?: return
        if (form.isSubmitting) return
        if (form.totalKg <= 0.0) {
            updateForm { it.copy(errorMessage = "Informe o peso de pelo menos um material.") }
            return
        }
        val uid = authRepository.currentUserId ?: return

        viewModelScope.launch {
            updateForm { it.copy(isSubmitting = true, errorMessage = null) }
            try {
                pickupRepository.completePickup(
                    pickupId = form.pickup.id,
                    collectorId = uid,
                    weightsKg = form.weightsKg.filterValues { it > 0.0 }
                )
                _uiState.update { it.copy(completion = null) }
                _uiEvent.send(CollectorPickupsUiEvent.Completed)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                updateForm {
                    it.copy(isSubmitting = false, errorMessage = e.userMessage("Não foi possível registrar a conclusão."))
                }
            }
        }
    }

    private fun updateForm(transform: (CompletionForm) -> CompletionForm) {
        _uiState.update { state ->
            val form = state.completion ?: return@update state
            state.copy(completion = transform(form))
        }
    }

    companion object {
        const val WEIGHT_STEP_KG = 0.5
        private const val DEFAULT_WEIGHT_KG = 1.0
        private const val MAX_WEIGHT_KG = 500.0
    }
}
