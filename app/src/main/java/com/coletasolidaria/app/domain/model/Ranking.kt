package com.coletasolidaria.app.domain.model

data class RankingEntry(
    val position: Int,
    val residentId: String,
    val name: String,
    val points: Int,
    val completedPickups: Int,
    val isCurrentUser: Boolean
)

/**
 * Ranking geral de engajamento, calculado a partir das coletas salvas no Firebase.
 * Entram somente os moradores que já agendaram pelo menos uma coleta.
 * Pontos = coletas concluídas × [Gamification.POINTS_PER_COMPLETED_PICKUP].
 */
object Ranking {

    fun fromPickups(pickups: List<Pickup>, currentUserId: String?): List<RankingEntry> {
        return pickups
            .filter { it.residentId.isNotBlank() }
            .groupBy { it.residentId }
            .map { (residentId, residentPickups) ->
                val completed = residentPickups.count { it.status == PickupStatus.COMPLETED }
                // Usa o nome da coleta mais recente (caso o morador tenha mudado o nome).
                val name = residentPickups.maxByOrNull { it.createdAt }?.residentName
                    ?.takeIf { it.isNotBlank() } ?: "Morador(a)"
                Triple(residentId, name, completed)
            }
            .sortedWith(
                compareByDescending<Triple<String, String, Int>> { it.third }
                    .thenBy { it.second.lowercase() }
            )
            .mapIndexed { index, (residentId, name, completed) ->
                RankingEntry(
                    position = index + 1,
                    residentId = residentId,
                    name = name,
                    points = completed * Gamification.POINTS_PER_COMPLETED_PICKUP,
                    completedPickups = completed,
                    isCurrentUser = residentId == currentUserId
                )
            }
    }
}
