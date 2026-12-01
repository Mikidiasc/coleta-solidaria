package com.coletasolidaria.app.data.repository

import com.coletasolidaria.app.data.dto.PickupDto
import com.coletasolidaria.app.data.dto.toDomain
import com.coletasolidaria.app.data.dto.toDto
import com.coletasolidaria.app.data.firebase.AppException
import com.coletasolidaria.app.data.firebase.asDatabaseAppException
import com.coletasolidaria.app.data.firebase.awaitTask
import com.coletasolidaria.app.data.firebase.toAppException
import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.Pickup
import com.coletasolidaria.app.domain.model.PickupStatus
import com.coletasolidaria.app.domain.repository.PickupRepository
import com.google.firebase.Firebase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.MutableData
import com.google.firebase.database.Query
import com.google.firebase.database.Transaction
import com.google.firebase.database.ValueEventListener
import com.google.firebase.database.database
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Coletas ficam em pickups/{pickupId}. As mudanças de status usam transações do
 * Realtime Database para que dois catadores não aceitem a mesma coleta e para que
 * o morador não cancele uma coleta que acabou de ser aceita.
 */
class FirebasePickupRepository(
    private val database: FirebaseDatabase = Firebase.database
) : PickupRepository {

    private fun pickupsRef() = database.reference.child(PICKUPS_NODE)

    override fun observeResidentPickups(residentId: String): Flow<List<Pickup>> =
        pickupsRef().orderByChild(FIELD_RESIDENT_ID).equalTo(residentId).observeList()

    override fun observeAllPickups(): Flow<List<Pickup>> =
        pickupsRef().observeList()

    override fun observeAvailablePickups(): Flow<List<Pickup>> =
        pickupsRef().orderByChild(FIELD_STATUS).equalTo(PickupStatus.PENDING.name).observeList()

    override fun observeCollectorPickups(collectorId: String): Flow<List<Pickup>> =
        pickupsRef().orderByChild(FIELD_COLLECTOR_ID).equalTo(collectorId).observeList()

    override fun observePickup(pickupId: String): Flow<Pickup?> = callbackFlow {
        val ref = pickupsRef().child(pickupId)
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.toPickup())
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toAppException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun schedulePickup(pickup: Pickup): String {
        val ref = pickupsRef().push()
        val id = ref.key ?: throw AppException("Não foi possível gerar a solicitação.")
        val toSave = pickup.copy(
            id = id,
            status = PickupStatus.PENDING,
            collectorId = null,
            collectorName = null,
            createdAt = System.currentTimeMillis()
        )
        try {
            ref.setValue(toSave.toDto()).awaitTask()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e.asDatabaseAppException()
        }
        return id
    }

    override suspend fun cancelPickup(pickupId: String, residentId: String) {
        runPickupTransaction(
            pickupId = pickupId,
            rejectedMessage = "Esta coleta não está mais pendente e não pode ser cancelada."
        ) { data ->
            val isOwner = data.child(FIELD_RESIDENT_ID).getValue(String::class.java) == residentId
            val isPending = data.child(FIELD_STATUS).getValue(String::class.java) == PickupStatus.PENDING.name
            if (isOwner && isPending) {
                data.child(FIELD_STATUS).value = PickupStatus.CANCELLED.name
                data.child("cancelledAt").value = System.currentTimeMillis()
                true
            } else {
                false
            }
        }
    }

    override suspend fun acceptPickup(pickupId: String, collectorId: String, collectorName: String) {
        runPickupTransaction(
            pickupId = pickupId,
            rejectedMessage = "Esta coleta já foi aceita por outro catador ou foi cancelada."
        ) { data ->
            val isPending = data.child(FIELD_STATUS).getValue(String::class.java) == PickupStatus.PENDING.name
            if (isPending) {
                data.child(FIELD_STATUS).value = PickupStatus.ACCEPTED.name
                data.child(FIELD_COLLECTOR_ID).value = collectorId
                data.child("collectorName").value = collectorName
                data.child("acceptedAt").value = System.currentTimeMillis()
                true
            } else {
                false
            }
        }
    }

    override suspend fun completePickup(
        pickupId: String,
        collectorId: String,
        weightsKg: Map<MaterialType, Double>
    ) {
        runPickupTransaction(
            pickupId = pickupId,
            rejectedMessage = "Só é possível concluir coletas que você aceitou."
        ) { data ->
            val isMine = data.child(FIELD_COLLECTOR_ID).getValue(String::class.java) == collectorId
            val isAccepted = data.child(FIELD_STATUS).getValue(String::class.java) == PickupStatus.ACCEPTED.name
            if (isMine && isAccepted) {
                data.child(FIELD_STATUS).value = PickupStatus.COMPLETED.name
                data.child("completedAt").value = System.currentTimeMillis()
                data.child("weightsKg").value = weightsKg.mapKeys { it.key.name }
                true
            } else {
                false
            }
        }
    }

    // ---------------------------------------------------------------------------------

    private fun Query.observeList(): Flow<List<Pickup>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.children.mapNotNull { it.toPickup() })
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toAppException())
            }
        }
        addValueEventListener(listener)
        awaitClose { removeEventListener(listener) }
    }

    private fun DataSnapshot.toPickup(): Pickup? = runCatching {
        getValue(PickupDto::class.java)?.toDomain(fallbackId = key.orEmpty())
    }.getOrNull()

    /**
     * Executa uma transação no nó da coleta. [update] altera os dados e devolve true,
     * ou devolve false para abortar (ex.: status já mudou).
     *
     * Um listener fica ativo durante a transação para que ela comece com o valor real
     * do servidor (sem ele, a primeira tentativa recebe null e precisa de mais idas ao servidor).
     */
    private suspend fun runPickupTransaction(
        pickupId: String,
        rejectedMessage: String,
        update: (MutableData) -> Boolean
    ) {
        val ref = pickupsRef().child(pickupId)
        val keepSynced = FirstValueListener()
        ref.addValueEventListener(keepSynced)
        try {
            val current = keepSynced.firstValue.await()
            if (!current.exists()) throw AppException("Coleta não encontrada.")

            suspendCancellableCoroutine<Unit> { continuation ->
                ref.runTransaction(object : Transaction.Handler {
                    override fun doTransaction(currentData: MutableData): Transaction.Result {
                        if (currentData.value == null) {
                            // Cache local vazio: confirma e deixa o servidor reenviar o valor real.
                            return Transaction.success(currentData)
                        }
                        return if (update(currentData)) {
                            Transaction.success(currentData)
                        } else {
                            Transaction.abort()
                        }
                    }

                    override fun onComplete(
                        error: DatabaseError?,
                        committed: Boolean,
                        currentData: DataSnapshot?
                    ) {
                        if (!continuation.isActive) return
                        when {
                            error != null -> continuation.resumeWithException(error.toAppException())
                            !committed || currentData?.exists() != true ->
                                continuation.resumeWithException(AppException(rejectedMessage))
                            else -> continuation.resume(Unit)
                        }
                    }
                })
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw e.asDatabaseAppException()
        } finally {
            ref.removeEventListener(keepSynced)
        }
    }

    private class FirstValueListener : ValueEventListener {
        val firstValue = CompletableDeferred<DataSnapshot>()

        override fun onDataChange(snapshot: DataSnapshot) {
            firstValue.complete(snapshot)
        }

        override fun onCancelled(error: DatabaseError) {
            firstValue.completeExceptionally(error.toAppException())
        }
    }

    companion object {
        const val PICKUPS_NODE = "pickups"
        private const val FIELD_RESIDENT_ID = "residentId"
        private const val FIELD_COLLECTOR_ID = "collectorId"
        private const val FIELD_STATUS = "status"
    }
}
