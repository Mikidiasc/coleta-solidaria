package com.coletasolidaria.app.data.dto

import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.domain.model.TimeSlot
import java.time.LocalDate

/**
 * Formato salvo em pickups/{pickupId} no Realtime Database.
 * Datas de agendamento em ISO (yyyy-MM-dd); horários de eventos em milissegundos.
 */
data class PickupDto(
    var id: String = "",
    var residentId: String = "",
    var residentName: String = "",
    var address: String = "",
    var neighborhood: String = "",
    var complement: String = "",
    var date: String = "",
    var timeSlot: String = "",
    var materials: List<String> = emptyList(),
    var status: String = PickupStatus.PENDING.name,
    var collectorId: String? = null,
    var collectorName: String? = null,
    var createdAt: Long = 0L,
    var acceptedAt: Long? = null,
    var completedAt: Long? = null,
    var cancelledAt: Long? = null,
    var weightsKg: Map<String, Double> = emptyMap()
)

fun Pickup.toDto() = PickupDto(
    id = id,
    residentId = residentId,
    residentName = residentName,
    address = address,
    neighborhood = neighborhood,
    complement = complement,
    date = date.toString(),
    timeSlot = timeSlot.name,
    materials = materials.map { it.name },
    status = status.name,
    collectorId = collectorId,
    collectorName = collectorName,
    createdAt = createdAt,
    acceptedAt = acceptedAt,
    completedAt = completedAt,
    cancelledAt = cancelledAt,
    weightsKg = weightsKg.mapKeys { it.key.name }
)

/** Converte para o domínio; devolve null se o registro estiver incompleto ou corrompido. */
fun PickupDto.toDomain(fallbackId: String): Pickup? {
    val parsedDate = runCatching { LocalDate.parse(date) }.getOrNull() ?: return null
    val parsedSlot = TimeSlot.fromName(timeSlot) ?: return null
    val parsedStatus = PickupStatus.fromName(status) ?: return null
    return Pickup(
        id = id.ifBlank { fallbackId },
        residentId = residentId,
        residentName = residentName,
        address = address,
        neighborhood = neighborhood,
        complement = complement,
        date = parsedDate,
        timeSlot = parsedSlot,
        materials = materials.mapNotNull { MaterialType.fromName(it) },
        status = parsedStatus,
        collectorId = collectorId,
        collectorName = collectorName,
        createdAt = createdAt,
        acceptedAt = acceptedAt,
        completedAt = completedAt,
        cancelledAt = cancelledAt,
        weightsKg = weightsKg.mapNotNull { (key, value) ->
            MaterialType.fromName(key)?.let { it to value }
        }.toMap()
    )
}
