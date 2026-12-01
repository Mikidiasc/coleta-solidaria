package com.coletasolidaria.app.ui.screens.resident.impact

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.Gamification
import com.coletasolidaria.app.domain.model.ImpactSummary
import com.coletasolidaria.app.domain.model.RankingEntry
import com.coletasolidaria.app.domain.model.Ranking
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.InitialsAvatar
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.util.NumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ResidentImpactUiState(
    val isLoading: Boolean = true,
    val impact: ImpactSummary = ImpactSummary(),
    val ranking: List<RankingEntry> = emptyList()
) {
    val myPosition: Int?
        get() = ranking.firstOrNull { it.isCurrentUser }?.position
}

class ResidentImpactViewModel(
    private val authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResidentImpactUiState())
    val uiState: StateFlow<ResidentImpactUiState> = _uiState.asStateFlow()

    init {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(isLoading = false) }
        } else {
            viewModelScope.launch {
                // Todas as coletas: as do morador geram o impacto; o conjunto gera o ranking geral.
                pickupRepository.observeAllPickups()
                    .catch { _uiState.update { it.copy(isLoading = false) } }
                    .collect { allPickups ->
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                impact = ImpactSummary.from(allPickups.filter { it.residentId == uid }),
                                ranking = Ranking.fromPickups(allPickups, currentUserId = uid)
                            )
                        }
                    }
            }
        }
    }
}

@Composable
fun ResidentImpactScreen(
    bottomBar: @Composable () -> Unit,
    viewModel: ResidentImpactViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Impacto e ranking") },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            LoadingState(modifier = Modifier.padding(innerPadding))
        } else {
            ImpactContent(
                uiState = uiState,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Composable
private fun ImpactContent(
    uiState: ResidentImpactUiState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HighlightCard(
                icon = Icons.Outlined.Recycling,
                value = NumberFormatter.integer(uiState.impact.points),
                label = "Seus pontos",
                modifier = Modifier.weight(1f)
            )
            HighlightCard(
                icon = Icons.Outlined.EmojiEvents,
                value = uiState.myPosition?.let { "#$it" } ?: "–",
                label = "No ranking geral",
                modifier = Modifier.weight(1f)
            )
        }

        SectionTitle(text = "Seu impacto ambiental estimado")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ImpactTile(
                icon = Icons.Outlined.Inventory2,
                value = NumberFormatter.kg(uiState.impact.recycledKg),
                label = "material reciclado",
                modifier = Modifier.weight(1f)
            )
            ImpactTile(
                icon = Icons.Outlined.Eco,
                value = NumberFormatter.kg(uiState.impact.co2AvoidedKg),
                label = "de CO₂ evitado",
                modifier = Modifier.weight(1f)
            )
        }
        Text(
            text = "Estimativas calculadas a partir do peso registrado nas suas coletas concluídas.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        SectionTitle(text = "Ranking geral de engajamento")
        Text(
            text = "Moradores que já agendaram coletas. Cada coleta concluída vale " +
                    "${Gamification.POINTS_PER_COMPLETED_PICKUP} pontos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (uiState.ranking.isEmpty()) {
            AppCard {
                Text(
                    text = "Ninguém agendou coletas ainda. Agende a sua e apareça no ranking!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            AppCard(contentPadding = PaddingValues(vertical = 4.dp), spacing = 0.dp) {
                uiState.ranking.forEach { entry -> RankingRow(entry = entry) }
            }
        }
    }
}

@Composable
private fun HighlightCard(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        bordered = false,
        spacing = 4.dp
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun ImpactTile(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    AppCard(modifier = modifier, contentPadding = PaddingValues(12.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = icon,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.primary,
                size = 36.dp,
                iconSize = 18.dp
            )
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun RankingRow(entry: RankingEntry) {
    val isTop3 = entry.position <= 3
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                if (entry.isCurrentUser) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLowest
            )
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    if (isTop3) MaterialTheme.colorScheme.tertiaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0f)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = entry.position.toString(),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = if (isTop3) MaterialTheme.colorScheme.onTertiaryContainer
                else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        InitialsAvatar(
            name = entry.name,
            containerColor = if (entry.isCurrentUser) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = if (entry.isCurrentUser) MaterialTheme.colorScheme.onPrimary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            size = 36.dp
        )
        Text(
            text = if (entry.isCurrentUser) "Você (${entry.name.substringBefore(" ")})" else entry.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = NumberFormatter.points(entry.points),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
