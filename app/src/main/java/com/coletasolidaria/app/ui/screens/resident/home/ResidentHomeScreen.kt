package com.coletasolidaria.app.ui.screens.resident.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Recycling
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.ErrorBanner
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.SectionTitle
import com.coletasolidaria.app.util.NumberFormatter

@Composable
fun ResidentHomeScreen(
    bottomBar: @Composable () -> Unit,
    onScheduleClick: () -> Unit,
    onLogout: () -> Unit,
    viewModel: ResidentHomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val title = if (uiState.firstName.isBlank()) "Olá!" else "Olá, ${uiState.firstName}"

    Scaffold(
        topBar = {
            ColetaSolidariaTopBar(
                title = title,
                onLogout = {
                    viewModel.logout()
                    onLogout()
                }
            )
        },
        bottomBar = bottomBar,
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        if (uiState.isLoading) {
            LoadingState(modifier = Modifier.padding(innerPadding))
        } else Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            uiState.errorMessage?.let { ErrorBanner(message = it) }

            PointsCard(uiState = uiState)

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SectionTitle(text = "Seu impacto")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ImpactTile(
                        icon = Icons.Outlined.Inventory2,
                        value = NumberFormatter.kg(uiState.impact.recycledKg),
                        label = "reciclados",
                        modifier = Modifier.weight(1f)
                    )
                    ImpactTile(
                        icon = Icons.Outlined.Recycling,
                        value = NumberFormatter.integer(uiState.impact.completedPickups),
                        label = "coletas",
                        modifier = Modifier.weight(1f)
                    )
                    ImpactTile(
                        icon = Icons.Outlined.Eco,
                        value = NumberFormatter.kg(uiState.impact.co2AvoidedKg),
                        label = "CO₂ evitado",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            ScheduleCallToAction(onClick = onScheduleClick)
        }
    }
}

@Composable
private fun PointsCard(uiState: ResidentHomeUiState) {
    val points = uiState.impact.points
    val level = uiState.level
    val onPrimary = MaterialTheme.colorScheme.onPrimary

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primary,
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Seus pontos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = onPrimary.copy(alpha = 0.85f)
                )
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(onPrimary.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = onPrimary, modifier = Modifier.size(14.dp))
                    Text(
                        text = "Nível ${level.name}",
                        style = MaterialTheme.typography.labelMedium,
                        color = onPrimary
                    )
                }
            }

            Text(
                text = NumberFormatter.points(points),
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold,
                color = onPrimary
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(onPrimary.copy(alpha = 0.25f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(level.progress(points))
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(onPrimary)
                )
            }

            val nextLevelText = level.pointsToNextLevel(points)?.let { missing ->
                "$missing pts para o nível ${level.nextLevelName}"
            } ?: "Você está no nível máximo"
            val rankingText = uiState.rankingPosition?.let { " · #$it no ranking geral" }.orEmpty()

            Text(
                text = nextLevelText + rankingText,
                style = MaterialTheme.typography.bodySmall,
                color = onPrimary.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ImpactTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    AppCard(
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
        spacing = 4.dp
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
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

@Composable
private fun ScheduleCallToAction(onClick: () -> Unit) {
    AppCard(
        onClick = onClick,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        bordered = false
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.CalendarMonth,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                size = 48.dp,
                iconSize = 24.dp
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Agendar nova coleta",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Papel, plástico, vidro, metal e mais",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}
