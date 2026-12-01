package com.coletasolidaria.app.ui.navigation

import kotlinx.serialization.Serializable

sealed interface ColetaSolidariaDestination {

    // ---------- Acesso ----------
    @Serializable
    data object Welcome : ColetaSolidariaDestination

    @Serializable
    data object Login : ColetaSolidariaDestination

    /** [userType] = nome de UserType (RESIDENT ou COLLECTOR). */
    @Serializable
    data class SignUp(val userType: String) : ColetaSolidariaDestination

    // ---------- Morador ----------
    @Serializable
    data object ResidentHome : ColetaSolidariaDestination

    @Serializable
    data object SchedulePickup : ColetaSolidariaDestination

    @Serializable
    data class ScheduleSuccess(val pickupId: String) : ColetaSolidariaDestination

    @Serializable
    data object ResidentPickups : ColetaSolidariaDestination

    @Serializable
    data class ResidentPickupDetail(val pickupId: String) : ColetaSolidariaDestination

    @Serializable
    data object ResidentImpact : ColetaSolidariaDestination

    @Serializable
    data object ResidentLearn : ColetaSolidariaDestination

    @Serializable
    data object ResidentAssistant : ColetaSolidariaDestination

    // ---------- Catador ----------
    @Serializable
    data object CollectorAvailable : ColetaSolidariaDestination

    @Serializable
    data class CollectorRequestDetail(val pickupId: String) : ColetaSolidariaDestination

    @Serializable
    data object CollectorPickups : ColetaSolidariaDestination

    @Serializable
    data object CollectorHistory : ColetaSolidariaDestination

    @Serializable
    data object CollectorAssistant : ColetaSolidariaDestination
}
