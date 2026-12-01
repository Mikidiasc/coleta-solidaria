package com.coletasolidaria.app.ui.screens.collector.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.data.firebase.userMessage
import com.coletasolidaria.app.data.repository.FirebaseAuthRepository
import com.coletasolidaria.app.data.repository.FirebasePickupRepository
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MessageState
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.ui.theme.CompletedContainer
import com.coletasolidaria.app.ui.theme.OnCompletedContainer
import com.coletasolidaria.app.ui.theme.color
import com.coletasolidaria.app.util.DateFormatter
import com.coletasolidaria.app.util.NumberFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CollectorHistoryUiState(
    val isLoading: Boolean = true,
    val completed: List<Pickup> = emptyList(),
    val errorMessage: String? = null
) {
    val totalKg: Double
        get() = completed.sumOf { it.totalWeightKg }

    /** Peso total por material, do maior para o menor. */
    val kgByMaterial: List<Pair<MaterialType, Double>>
        get() = completed
            .flatMap { it.weightsKg.entries }
            .groupBy({ it.key }, { it.value })
            .map { (material, weights) -> material to weights.sum() }
            .filter { it.second > 0.0 }
            .sortedByDescending { it.second }
}

class CollectorHistoryViewModel(
    authRepository: AuthRepository = FirebaseAuthRepository(),
    private val pickupRepository: PickupRepository = FirebasePickupRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(CollectorHistoryUiState())
    val uiState: StateFlow<CollectorHistoryUiState> = _uiState.asStateFlow()

    init {
        val uid = authRepository.currentUserId
        if (uid == null) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Sessão expirada. Entre novamente.") }
        } else {
            viewModelScope.launch {
                pickupRepository.observeCollectorPickups(uid)
                    .catch { error ->
                        _uiState.update {
                            it.copy(isLoading = false, errorMessage = error.userMessage("Não foi possível carregar o histórico."))
                        }
                    }
                    .collect { pickups ->
                        val completed = pickups
                            .filter { it.status == PickupStatus.COMPLETED }
                            .sortedByDescending { it.completedAt ?: 0L }
                        _uiState.update { it.copy(isLoading = false, errorMessage = null, completed = completed) }
                    }
            }
        }
    }
}

@Composable
fun CollectorHistoryScreen(
    bottomBar: @Composable () -> Unit,
    viewModel: CollectorHistoryViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { ColetaSolidariaTopBar(title = "Histórico") },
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

            uiState.completed.isEmpty() -> MessageState(
                icon = Icons.Outlined.History,
                title = "Nenhuma coleta concluída ainda",
                message = "Quando você registrar a conclusão de uma coleta, ela aparece aqui.",
                modifier = Modifier.padding(innerPadding)
            )

            else -> HistoryContent(uiState = uiState, modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
private fun HistoryContent(uiState: CollectorHistoryUiState, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatCard(
                icon = Icons.Outlined.CheckCircle,
                value = NumberFormatter.integer(uiState.completed.size),
                label = if (uiState.completed.size == 1) "coleta concluída" else "coletas concluídas",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f)
            )
            StatCard(
                icon = Icons.Outlined.Inventory2,
                value = NumberFormatter.kg(uiState.totalKg),
                label = "material recolhido",
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f)
            )
        }

        val byMaterial = uiState.kgByMaterial
        if (byMaterial.isNotEmpty()) {
            AppCard(spacing = 10.dp) {
                Text(text = "Por material", style = MaterialTheme.typography.titleSmall)
                val max = byMaterial.maxOf { it.second }
                byMaterial.forEach { (material, kg) ->
                    MaterialBar(material = material, kg = kg, fraction = (kg / max).toFloat())
                }
            }
        }

        SectionTitle(text = "Coletas realizadas")
        AppCard(contentPadding = PaddingValues(vertical = 4.dp), spacing = 0.dp) {
            uiState.completed.forEach { pickup -> HistoryRow(pickup = pickup) }
        }
    }
}

@Composable
private fun StatCard(
    icon: ImageVector,
    value: String,
    label: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier
) {
    AppCard(modifier = modifier, containerColor = containerColor, bordered = false, spacing = 4.dp) {
        Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = contentColor)
    }
}

@Composable
private fun MaterialBar(material: MaterialType, kg: Double, fraction: Float) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = material.label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.width(76.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainer)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0.02f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(material.color())
            )
        }
        Text(
            text = NumberFormatter.kg(kg),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.width(56.dp)
        )
    }
}

@Composable
private fun HistoryRow(pickup: Pickup) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconCircle(
            icon = Icons.Filled.Check,
            containerColor = CompletedContainer,
            contentColor = OnCompletedContainer,
            size = 32.dp,
            iconSize = 16.dp
        )
        Column(modifier = Modifier.weight(1f)) {
            val title = listOf(pickup.materialsLabel, pickup.neighborhood)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = pickup.completedAt?.let { DateFormatter.dayMonth(DateFormatter.toLocalDate(it)) }
                    ?: DateFormatter.dayMonth(pickup.date),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = NumberFormatter.kg(pickup.totalWeightKg),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
