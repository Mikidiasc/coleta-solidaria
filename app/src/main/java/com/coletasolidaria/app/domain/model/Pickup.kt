package com.coletasolidaria.app.domain.model

import java.time.LocalDate

/** Tipos de material reciclável aceitos nas coletas. */
enum class MaterialType(val label: String) {
    PAPER("Papel"),
    PLASTIC("Plástico"),
    GLASS("Vidro"),
    METAL("Metal"),
    ELECTRONICS("Eletrônicos"),
    COOKING_OIL("Óleo de cozinha");

    companion object {
        fun fromName(name: String?): MaterialType? = entries.firstOrNull { it.name == name }
    }
}

/**
 * Ciclo de vida de uma solicitação de coleta:
 * PENDING -> ACCEPTED -> COMPLETED, ou PENDING -> CANCELLED (só o morador cancela).
 */
enum class PickupStatus(val label: String) {
    PENDING("Pendente"),
    ACCEPTED("Aceita"),
    COMPLETED("Concluída"),
    CANCELLED("Cancelada");

    companion object {
        fun fromName(name: String?): PickupStatus? = entries.firstOrNull { it.name == name }
    }
}

/** Faixas de horário oferecidas ao morador. */
enum class TimeSlot(val label: String, val startHour: Int) {
    SLOT_08_10("08h–10h", 8),
    SLOT_10_12("10h–12h", 10),
    SLOT_14_16("14h–16h", 14),
    SLOT_16_18("16h–18h", 16);

    companion object {
        fun fromName(name: String?): TimeSlot? = entries.firstOrNull { it.name == name }
    }
}

/** Uma solicitação de coleta feita por um morador. */
data class Pickup(
    val id: String = "",
    val residentId: String,
    val residentName: String,
    val address: String,
    val neighborhood: String,
    val complement: String = "",
    val date: LocalDate,
    val timeSlot: TimeSlot,
    val materials: List<MaterialType>,
    val status: PickupStatus = PickupStatus.PENDING,
    val collectorId: String? = null,
    val collectorName: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val acceptedAt: Long? = null,
    val completedAt: Long? = null,
    val cancelledAt: Long? = null,
    val weightsKg: Map<MaterialType, Double> = emptyMap()
) {
    val totalWeightKg: Double
        get() = weightsKg.values.sum()

    val materialsLabel: String
        get() = materials.joinToString(", ") { it.label }

    val fullAddress: String
        get() = listOf(address, neighborhood).filter { it.isNotBlank() }.joinToString(" – ")

    val canBeCancelled: Boolean
        get() = status == PickupStatus.PENDING

    val isActive: Boolean
        get() = status == PickupStatus.PENDING || status == PickupStatus.ACCEPTED

    /** Código curto para exibição, ex.: "#K3F9A". */
    val displayCode: String
        get() = "#" + id.filter { it.isLetterOrDigit() }.takeLast(5).uppercase()
}
