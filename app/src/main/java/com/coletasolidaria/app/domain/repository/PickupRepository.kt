package com.coletasolidaria.app.domain.repository

import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import kotlinx.coroutines.flow.Flow

interface PickupRepository {

    /** Todas as coletas solicitadas por um morador (atualiza em tempo real). */
    fun observeResidentPickups(residentId: String): Flow<List<Pickup>>

    /** Todas as coletas (usado para montar o ranking geral). */
    fun observeAllPickups(): Flow<List<Pickup>>

    /** Solicitações pendentes, visíveis para todos os catadores. */
    fun observeAvailablePickups(): Flow<List<Pickup>>

    /** Coletas aceitas ou concluídas por um catador. */
    fun observeCollectorPickups(collectorId: String): Flow<List<Pickup>>

    fun observePickup(pickupId: String): Flow<Pickup?>

    /** Cria a solicitação com status PENDING e devolve o id gerado. */
    suspend fun schedulePickup(pickup: Pickup): String

    /** Morador cancela uma coleta que ainda está pendente. */
    suspend fun cancelPickup(pickupId: String, residentId: String)

    /** Catador aceita uma coleta pendente (falha se outro catador aceitou antes). */
    suspend fun acceptPickup(pickupId: String, collectorId: String, collectorName: String)

    /** Catador registra a conclusão de uma coleta que ele aceitou. */
    suspend fun completePickup(
        pickupId: String,
        collectorId: String,
        weightsKg: Map<MaterialType, Double>
    )
}
