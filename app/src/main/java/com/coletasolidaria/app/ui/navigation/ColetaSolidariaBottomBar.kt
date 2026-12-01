@file:Suppress("DEPRECATION")

package com.coletasolidaria.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.currentBackStackEntryAsState
import kotlin.reflect.KClass

data class BottomNavItem(
    val destination: ColetaSolidariaDestination,
    val destinationClass: KClass<out ColetaSolidariaDestination>,
    val label: String,
    val icon: ImageVector
)

val residentBottomNavItems = listOf(
    BottomNavItem(
        destination = ColetaSolidariaDestination.ResidentHome,
        destinationClass = ColetaSolidariaDestination.ResidentHome::class,
        label = "Início",
        icon = Icons.Outlined.Home
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.ResidentPickups,
        destinationClass = ColetaSolidariaDestination.ResidentPickups::class,
        label = "Coletas",
        icon = Icons.Outlined.Assignment
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.ResidentImpact,
        destinationClass = ColetaSolidariaDestination.ResidentImpact::class,
        label = "Impacto",
        icon = Icons.Outlined.EmojiEvents
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.ResidentLearn,
        destinationClass = ColetaSolidariaDestination.ResidentLearn::class,
        label = "Aprender",
        icon = Icons.Outlined.MenuBook
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.ResidentAssistant,
        destinationClass = ColetaSolidariaDestination.ResidentAssistant::class,
        label = "Assistente",
        icon = Icons.Outlined.SmartToy
    )
)

val collectorBottomNavItems = listOf(
    BottomNavItem(
        destination = ColetaSolidariaDestination.CollectorAvailable,
        destinationClass = ColetaSolidariaDestination.CollectorAvailable::class,
        label = "Disponíveis",
        icon = Icons.Outlined.Inventory2
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.CollectorPickups,
        destinationClass = ColetaSolidariaDestination.CollectorPickups::class,
        label = "Minhas coletas",
        icon = Icons.Outlined.Assignment
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.CollectorHistory,
        destinationClass = ColetaSolidariaDestination.CollectorHistory::class,
        label = "Histórico",
        icon = Icons.Outlined.History
    ),
    BottomNavItem(
        destination = ColetaSolidariaDestination.CollectorAssistant,
        destinationClass = ColetaSolidariaDestination.CollectorAssistant::class,
        label = "Assistente",
        icon = Icons.Outlined.SmartToy
    )
)

@Composable
fun ColetaSolidariaBottomBar(
    navController: NavController,
    items: List<BottomNavItem>
) {
    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination
    val rootDestination = items.first().destination

    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        items.forEach { item ->
            val isSelected = currentDestination?.hierarchy?.any {
                it.hasRoute(item.destinationClass)
            } == true

            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (item.destination == rootDestination) {
                        // Volta direto para a tela inicial do perfil, descartando o que estiver por cima.
                        if (!navController.popBackStack(rootDestination, inclusive = false)) {
                            navController.navigate(rootDestination) { launchSingleTop = true }
                        }
                    } else {
                        // Sem saveState/restoreState: restaurar a pilha salva fazia o botão
                        // "Início" reabrir a tela anterior depois de agendar/aceitar uma coleta.
                        navController.navigate(item.destination) {
                            popUpTo(rootDestination)
                            launchSingleTop = true
                        }
                    }
                },
                icon = {
                    Icon(imageVector = item.icon, contentDescription = null)
                },
                label = {
                    Text(text = item.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                    indicatorColor = MaterialTheme.colorScheme.secondaryContainer
                )
            )
        }
    }
}
