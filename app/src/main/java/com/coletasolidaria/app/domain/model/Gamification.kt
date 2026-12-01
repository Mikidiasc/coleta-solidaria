package com.coletasolidaria.app.domain.model

data class Level(
    val name: String,
    val minPoints: Int,
    val nextLevelName: String?,
    val nextLevelMinPoints: Int?
) {
    /** Progresso (0..1) até o próximo nível. */
    fun progress(points: Int): Float {
        val next = nextLevelMinPoints ?: return 1f
        return ((points - minPoints).toFloat() / (next - minPoints)).coerceIn(0f, 1f)
    }

    fun pointsToNextLevel(points: Int): Int? =
        nextLevelMinPoints?.let { (it - points).coerceAtLeast(0) }
}

object Gamification {
    /** Pontos ganhos pelo morador a cada coleta concluída. */
    const val POINTS_PER_COMPLETED_PICKUP = 50

    /** Estimativa de CO₂ evitado por kg de material reciclado. */
    const val CO2_KG_PER_RECYCLED_KG = 1.5

    private val levels = listOf(
        Level(name = "Bronze", minPoints = 0, nextLevelName = "Prata", nextLevelMinPoints = 500),
        Level(name = "Prata", minPoints = 500, nextLevelName = "Ouro", nextLevelMinPoints = 1500),
        Level(name = "Ouro", minPoints = 1500, nextLevelName = null, nextLevelMinPoints = null)
    )

    fun levelFor(points: Int): Level = levels.last { points >= it.minPoints }
}

/** Resumo de impacto calculado a partir das coletas concluídas do morador. */
data class ImpactSummary(
    val completedPickups: Int = 0,
    val recycledKg: Double = 0.0,
    val co2AvoidedKg: Double = 0.0,
    val points: Int = 0
) {
    companion object {
        fun from(pickups: List<Pickup>): ImpactSummary {
            val completed = pickups.filter { it.status == PickupStatus.COMPLETED }
            val kg = completed.sumOf { it.totalWeightKg }
            return ImpactSummary(
                completedPickups = completed.size,
                recycledKg = kg,
                co2AvoidedKg = kg * Gamification.CO2_KG_PER_RECYCLED_KG,
                points = completed.size * Gamification.POINTS_PER_COMPLETED_PICKUP
            )
        }
    }
}
