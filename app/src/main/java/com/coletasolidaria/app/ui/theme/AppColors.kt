package com.coletasolidaria.app.ui.theme

import androidx.compose.ui.graphics.Color
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.PickupStatus

data class StatusColors(val container: Color, val content: Color)

fun PickupStatus.colors(): StatusColors = when (this) {
    PickupStatus.PENDING -> StatusColors(PendingContainer, OnPendingContainer)
    PickupStatus.ACCEPTED -> StatusColors(AcceptedContainer, OnAcceptedContainer)
    PickupStatus.COMPLETED -> StatusColors(CompletedContainer, OnCompletedContainer)
    PickupStatus.CANCELLED -> StatusColors(CancelledContainer, OnCancelledContainer)
}

fun MaterialType.color(): Color = when (this) {
    MaterialType.PAPER -> PaperBlue
    MaterialType.PLASTIC -> PlasticRed
    MaterialType.GLASS -> GlassGreen
    MaterialType.METAL -> MetalYellow
    MaterialType.ELECTRONICS -> ElectronicsGray
    MaterialType.COOKING_OIL -> OilBrown
}
