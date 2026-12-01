package com.coletasolidaria.app.ui.screens.collector.available

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalShipping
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.coletasolidaria.app.ui.components.AppCard
import com.coletasolidaria.app.ui.components.CollectorRequestCard
import com.coletasolidaria.app.ui.components.ColetaSolidariaTopBar
import com.coletasolidaria.app.ui.components.IconCircle
import com.coletasolidaria.app.ui.components.LoadingState
import com.coletasolidaria.app.ui.components.MessageState

@Composable
fun CollectorAvailableScreen(
    bottomBar: @Composable () -> Unit,
    onDetailsClick: (pickupId: String) -> Unit,
    onAccepted: () -> Unit,
    onLogout: () -> Unit,
    viewModel: CollectorAvailableViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                CollectorAvailableUiEvent.Accepted -> onAccepted()
                is CollectorAvailableUiEvent.ShowMessage -> snackbarHostState.showSnackbar(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            ColetaSolidariaTopBar(
                title = "Coletas disponíveis",
                onLogout = {
                    viewModel.logout()
                    onLogout()
                }
            )
        },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbarHostState) },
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

            else -> LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item(key = "header") {
                    GreetingCard(firstName = uiState.firstName, pendingCount = uiState.pickups.size)
                }
                if (uiState.pickups.isEmpty()) {
                    item(key = "empty") {
                        MessageState(
                            icon = Icons.Outlined.Inventory2,
                            title = "Nenhuma coleta pendente agora",
                            message = "Novas solicitações aparecem aqui automaticamente."
                        )
                    }
                } else {
                    items(uiState.pickups, key = { it.id }) { pickup ->
                        CollectorRequestCard(
                            pickup = pickup,
                            onDetailsClick = { onDetailsClick(pickup.id) },
                            onAcceptClick = { viewModel.onAcceptClicked(pickup.id) },
                            isAccepting = uiState.acceptingId == pickup.id,
                            acceptEnabled = uiState.acceptingId == null
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GreetingCard(firstName: String, pendingCount: Int) {
    AppCard(containerColor = MaterialTheme.colorScheme.tertiaryContainer, bordered = false) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconCircle(
                icon = Icons.Outlined.LocalShipping,
                containerColor = MaterialTheme.colorScheme.tertiary,
                contentColor = MaterialTheme.colorScheme.onTertiary,
                size = 48.dp,
                iconSize = 24.dp
            )
            Column {
                Text(
                    text = if (firstName.isBlank()) "Olá!" else "Olá, $firstName!",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Text(
                    text = when (pendingCount) {
                        0 -> "Nenhuma coleta pendente no momento"
                        1 -> "1 coleta pendente disponível"
                        else -> "$pendingCount coletas pendentes disponíveis"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}
