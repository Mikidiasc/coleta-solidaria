package com.coletasolidaria.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.coletasolidaria.app.domain.model.UserType
import com.coletasolidaria.app.ui.screens.collector.available.CollectorAvailableScreen
import com.coletasolidaria.app.ui.screens.collector.detail.CollectorRequestDetailScreen
import com.coletasolidaria.app.ui.screens.collector.history.CollectorHistoryScreen
import com.coletasolidaria.app.ui.screens.collector.pickups.CollectorPickupsScreen
import com.coletasolidaria.app.ui.screens.educational.AssistenteScreen
import com.coletasolidaria.app.ui.screens.login.LoginScreen
import com.coletasolidaria.app.ui.screens.resident.detail.ResidentPickupDetailScreen
import com.coletasolidaria.app.ui.screens.resident.home.ResidentHomeScreen
import com.coletasolidaria.app.ui.screens.resident.impact.ResidentImpactScreen
import com.coletasolidaria.app.ui.screens.resident.learn.ResidentLearnScreen
import com.coletasolidaria.app.ui.screens.resident.pickups.ResidentPickupsScreen
import com.coletasolidaria.app.ui.screens.resident.schedule.SchedulePickupScreen
import com.coletasolidaria.app.ui.screens.resident.schedule.ScheduleSuccessScreen
import com.coletasolidaria.app.ui.screens.signup.SignUpScreen
import com.coletasolidaria.app.ui.screens.welcome.WelcomeScreen

@Composable
fun ColetaSolidariaNavHost() {
    val navController = rememberNavController()

    val residentBottomBar: @Composable () -> Unit = {
        ColetaSolidariaBottomBar(navController = navController, items = residentBottomNavItems)
    }
    val collectorBottomBar: @Composable () -> Unit = {
        ColetaSolidariaBottomBar(navController = navController, items = collectorBottomNavItems)
    }

    NavHost(
        navController = navController,
        startDestination = ColetaSolidariaDestination.Welcome
    ) {
        // ---------------- Acesso ----------------

        composable<ColetaSolidariaDestination.Welcome> {
            WelcomeScreen(
                onNavigateToLogin = {
                    navController.navigate(ColetaSolidariaDestination.Login) {
                        popUpTo(ColetaSolidariaDestination.Welcome) { inclusive = true }
                    }
                },
                onNavigateToHome = { userType -> navController.navigateToHome(userType) }
            )
        }

        composable<ColetaSolidariaDestination.Login> {
            LoginScreen(
                onNavigateToHome = { userType -> navController.navigateToHome(userType) },
                onNavigateToSignUp = { userType ->
                    navController.navigate(ColetaSolidariaDestination.SignUp(userType.name))
                }
            )
        }

        composable<ColetaSolidariaDestination.SignUp> { backStackEntry ->
            val route = backStackEntry.toRoute<ColetaSolidariaDestination.SignUp>()
            val userType = UserType.fromName(route.userType) ?: UserType.RESIDENT
            SignUpScreen(
                userType = userType,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToHome = { type -> navController.navigateToHome(type) }
            )
        }

        // ---------------- Morador ----------------

        composable<ColetaSolidariaDestination.ResidentHome> {
            ResidentHomeScreen(
                bottomBar = residentBottomBar,
                onScheduleClick = { navController.navigate(ColetaSolidariaDestination.SchedulePickup) },
                onLogout = { navController.navigateToLogin() }
            )
        }

        composable<ColetaSolidariaDestination.SchedulePickup> {
            SchedulePickupScreen(
                onNavigateBack = { navController.popBackStack() },
                onScheduled = { pickupId ->
                    navController.navigate(ColetaSolidariaDestination.ScheduleSuccess(pickupId)) {
                        popUpTo(ColetaSolidariaDestination.SchedulePickup) { inclusive = true }
                    }
                }
            )
        }

        composable<ColetaSolidariaDestination.ScheduleSuccess> { backStackEntry ->
            val route = backStackEntry.toRoute<ColetaSolidariaDestination.ScheduleSuccess>()
            ScheduleSuccessScreen(
                pickupId = route.pickupId,
                onTrackClick = {
                    navController.navigate(ColetaSolidariaDestination.ResidentPickups) {
                        popUpTo(ColetaSolidariaDestination.ResidentHome)
                        launchSingleTop = true
                    }
                },
                onBackToHomeClick = {
                    navController.popBackStack(ColetaSolidariaDestination.ResidentHome, inclusive = false)
                }
            )
        }

        composable<ColetaSolidariaDestination.ResidentPickups> {
            ResidentPickupsScreen(
                bottomBar = residentBottomBar,
                onPickupClick = { pickupId ->
                    navController.navigate(ColetaSolidariaDestination.ResidentPickupDetail(pickupId))
                }
            )
        }

        composable<ColetaSolidariaDestination.ResidentPickupDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<ColetaSolidariaDestination.ResidentPickupDetail>()
            ResidentPickupDetailScreen(
                pickupId = route.pickupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable<ColetaSolidariaDestination.ResidentImpact> {
            ResidentImpactScreen(bottomBar = residentBottomBar)
        }

        composable<ColetaSolidariaDestination.ResidentLearn> {
            ResidentLearnScreen(bottomBar = residentBottomBar)
        }

        composable<ColetaSolidariaDestination.ResidentAssistant> {
            AssistenteScreen(bottomBar = residentBottomBar)
        }

        // ---------------- Catador ----------------

        composable<ColetaSolidariaDestination.CollectorAvailable> {
            CollectorAvailableScreen(
                bottomBar = collectorBottomBar,
                onDetailsClick = { pickupId ->
                    navController.navigate(ColetaSolidariaDestination.CollectorRequestDetail(pickupId))
                },
                onAccepted = { navController.navigateToCollectorPickups() },
                onLogout = { navController.navigateToLogin() }
            )
        }

        composable<ColetaSolidariaDestination.CollectorRequestDetail> { backStackEntry ->
            val route = backStackEntry.toRoute<ColetaSolidariaDestination.CollectorRequestDetail>()
            CollectorRequestDetailScreen(
                pickupId = route.pickupId,
                onNavigateBack = { navController.popBackStack() },
                onAccepted = { navController.navigateToCollectorPickups() },
                onGoToMyPickups = { navController.navigateToCollectorPickups() }
            )
        }

        composable<ColetaSolidariaDestination.CollectorPickups> {
            CollectorPickupsScreen(
                bottomBar = collectorBottomBar,
                onCompleted = {
                    navController.navigate(ColetaSolidariaDestination.CollectorHistory) {
                        popUpTo(ColetaSolidariaDestination.CollectorAvailable)
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<ColetaSolidariaDestination.CollectorHistory> {
            CollectorHistoryScreen(bottomBar = collectorBottomBar)
        }

        composable<ColetaSolidariaDestination.CollectorAssistant> {
            AssistenteScreen(bottomBar = collectorBottomBar)
        }
    }
}

/** Abre a tela inicial do perfil e limpa a pilha (o botão voltar não retorna ao login). */
private fun NavHostController.navigateToHome(userType: UserType) {
    val home = when (userType) {
        UserType.RESIDENT -> ColetaSolidariaDestination.ResidentHome
        UserType.COLLECTOR -> ColetaSolidariaDestination.CollectorAvailable
    }
    navigate(home) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateToLogin() {
    navigate(ColetaSolidariaDestination.Login) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

private fun NavHostController.navigateToCollectorPickups() {
    navigate(ColetaSolidariaDestination.CollectorPickups) {
        popUpTo(ColetaSolidariaDestination.CollectorAvailable)
        launchSingleTop = true
    }
}
