package com.coletasolidaria.app.ui.screens.resident.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.TimeSlot
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.util.DayMonthParser
import com.coletasolidaria.app.util.DayMonthResult
import com.coletasolidaria.app.util.Validators
import com.coletasolidaria.app.util.errorOrNull
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

data class SchedulePickupUiState(
    val address: String = "",
    val neighborhood: String = "",
    val complement: String = "",
    /** Somente os dígitos digitados (ex.: "1211" = 12/11). */
    val dateDigits: String = "",
    val resolvedDate: LocalDate? = null,
    val timeSlot: TimeSlot? = null,
    val materials: Set<MaterialType> = emptySet(),
    val addressError: String? = null,
    val neighborhoodError: String? = null,
    val dateError: String? = null,
    val timeSlotError: String? = null,
    val materialsError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false
)

sealed interface ScheduleFormEvent {
    data class AddressChanged(val value: String) : ScheduleFormEvent
    data class NeighborhoodChanged(val value: String) : ScheduleFormEvent
    data class ComplementChanged(val value: String) : ScheduleFormEvent
    data class DateChanged(val value: String) : ScheduleFormEvent
    data class TimeSlotSelected(val slot: TimeSlot) : ScheduleFormEvent
    data class MaterialToggled(val material: MaterialType) : ScheduleFormEvent
    data object ConfirmClicked : ScheduleFormEvent
}

sealed interface ScheduleUiEvent {
    data class Scheduled(val pickupId: String) : ScheduleUiEvent
}

class SchedulePickupViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SchedulePickupUiState())
    val uiState: StateFlow<SchedulePickupUiState> = _uiState.asStateFlow()

    private val _uiEvent = Channel<ScheduleUiEvent>(Channel.BUFFERED)
    val uiEvent = _uiEvent.receiveAsFlow()

    init {
        prefillAddress()
    }

    /** Preenche o endereço com o que o morador informou no cadastro. */
    private fun prefillAddress() {
        viewModelScope.launch {
            val profile = try {
                authRepository.getCurrentProfile()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            } ?: return@launch

            _uiState.update {
                it.copy(
                    address = it.address.ifBlank { profile.address },
                    neighborhood = it.neighborhood.ifBlank { profile.neighborhood },
                    complement = it.complement.ifBlank { profile.complement }
                )
            }
        }
    }

    fun onEvent(event: ScheduleFormEvent) {
        when (event) {
            is ScheduleFormEvent.AddressChanged -> _uiState.update {
                it.copy(address = event.value, addressError = null)
            }
            is ScheduleFormEvent.NeighborhoodChanged -> _uiState.update {
                it.copy(neighborhood = event.value, neighborhoodError = null)
            }
            is ScheduleFormEvent.ComplementChanged -> _uiState.update {
                it.copy(complement = event.value)
            }
            is ScheduleFormEvent.DateChanged -> onDateChanged(event.value)
            is ScheduleFormEvent.TimeSlotSelected -> _uiState.update {
                it.copy(timeSlot = event.slot, timeSlotError = null)
            }
            is ScheduleFormEvent.MaterialToggled -> _uiState.update {
                val materials = if (event.material in it.materials) {
                    it.materials - event.material
                } else {
                    it.materials + event.material
                }
                it.copy(materials = materials, materialsError = null)
            }
            ScheduleFormEvent.ConfirmClicked -> onConfirmClicked()
        }
    }

    private fun onDateChanged(raw: String) {
        val digits = raw.filter { it.isDigit() }.take(4)
        val result = if (digits.length == 4) DayMonthParser.parse(digits) else null
        _uiState.update {
            it.copy(
                dateDigits = digits,
                resolvedDate = (result as? DayMonthResult.Valid)?.date,
                // Mostra o erro assim que os 4 dígitos forem digitados.
                dateError = (result as? DayMonthResult.Invalid)?.errorMessage
            )
        }
    }

    private fun onConfirmClicked() {
        val state = _uiState.value

        val addressError = Validators.validateAddress(state.address).errorOrNull
        val neighborhoodError = Validators.validateRequired(state.neighborhood, "Informe o bairro").errorOrNull

        val dateResult = DayMonthParser.parse(state.dateDigits)
        val date = (dateResult as? DayMonthResult.Valid)?.date
        val dateError = (dateResult as? DayMonthResult.Invalid)?.errorMessage

        val timeSlotError = when {
            state.timeSlot == null -> "Escolha um horário"
            date == LocalDate.now() && state.timeSlot.startHour <= LocalTime.now().hour ->
                "Esse horário já começou. Escolha outro horário ou outra data."
            else -> null
        }
        val materialsError = if (state.materials.isEmpty()) "Selecione ao menos um material" else null

        if (listOf(addressError, neighborhoodError, dateError, timeSlotError, materialsError).any { it != null }) {
            _uiState.update {
                it.copy(
                    addressError = addressError,
                    neighborhoodError = neighborhoodError,
                    dateError = dateError,
                    timeSlotError = timeSlotError,
                    materialsError = materialsError
                )
            }
            return
        }

        schedule(state, date!!, state.timeSlot!!)
    }

    private fun schedule(state: SchedulePickupUiState, date: LocalDate, slot: TimeSlot) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                val uid = authRepository.currentUserId
                val profile = authRepository.getCurrentProfile()
                if (uid == null || profile == null) {
                    _uiState.update { it.copy(isLoading = false, generalError = "Sessão expirada. Entre novamente.") }
                    return@launch
                }

                val pickup = Pickup(
                    residentId = uid,
                    residentName = profile.name,
                    address = state.address.trim(),
                    neighborhood = state.neighborhood.trim(),
                    complement = state.complement.trim(),
                    date = date,
                    timeSlot = slot,
                    materials = MaterialType.entries.filter { it in state.materials }
                )
                val id = pickupRepository.schedulePickup(pickup)
                _uiEvent.send(ScheduleUiEvent.Scheduled(id))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, generalError = e.userMessage("Não foi possível agendar a coleta."))
                }
            }
        }
    }
}
