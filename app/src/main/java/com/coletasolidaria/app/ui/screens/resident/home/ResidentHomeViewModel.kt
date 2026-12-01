package com.coletasolidaria.app.ui.screens.resident.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Gamification
import com.coletasolidaria.app.domain.model.ImpactSummary
import com.coletasolidaria.app.domain.model.Level
import com.coletasolidaria.app.domain.model.Ranking
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResidentHomeUiState(
    val isLoading: Boolean = true,
    val firstName: String = "",
    val fullName: String = "",
    val impact: ImpactSummary = ImpactSummary(),
    val level: Level = Gamification.levelFor(0),
    val rankingPosition: Int? = null,
    val errorMessage: String? = null
)

class ResidentHomeViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResidentHomeUiState())
    val uiState: StateFlow<ResidentHomeUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    private fun load() {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Sessão expirada. Entre novamente.") }
            return
        }
        viewModelScope.launch {
            try {
                val profile = authRepository.getCurrentProfile()
                _uiState.update {
                    it.copy(firstName = profile?.firstName.orEmpty(), fullName = profile?.name.orEmpty())
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Sem o nome, a tela continua funcionando.
            }

            // Todas as coletas: as do morador geram o impacto; o conjunto gera o ranking geral.
            pickupRepository.observeAllPickups()
                .catch { error ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar suas coletas."))
                    }
                }
                .collect { allPickups ->
                    val impact = ImpactSummary.from(allPickups.filter { it.residentId == uid })
                    val position = Ranking.fromPickups(allPickups, currentUserId = uid)
                        .firstOrNull { it.isCurrentUser }?.position
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = null,
                            impact = impact,
                            level = Gamification.levelFor(impact.points),
                            rankingPosition = position
                        )
                    }
                }
        }
    }

    fun logout() {
        authRepository.signOut()
    }
}
