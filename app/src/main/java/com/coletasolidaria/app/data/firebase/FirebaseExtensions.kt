package com.coletasolidaria.app.data.firebase

import com.google.android.gms.tasks.Task
import com.google.firebase.database.DatabaseError
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Erro com mensagem pronta para mostrar ao usuário. */
class AppException(message: String, cause: Throwable? = null) : Exception(message, cause)

/** Mensagem amigável para qualquer erro vindo da camada de dados. */
fun Throwable.userMessage(default: String = "Algo deu errado. Tente novamente."): String =
    (this as? AppException)?.message ?: default

/** Aguarda uma Task do Firebase dentro de uma coroutine. */
suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine<T> { continuation ->
    addOnCompleteListener { task ->
        if (!continuation.isActive) return@addOnCompleteListener
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(
                task.exception ?: IllegalStateException("Operação do Firebase falhou")
            )
        }
    }
}

/** Traduz erros do Realtime Database para mensagens em português. */
fun DatabaseError.toAppException(): AppException {
    val message = when (code) {
        DatabaseError.PERMISSION_DENIED -> "Você não tem permissão para realizar esta ação."
        DatabaseError.DISCONNECTED,
        DatabaseError.NETWORK_ERROR -> "Sem conexão com a internet."
        else -> "Erro ao acessar o banco de dados. Tente novamente."
    }
    return AppException(message, toException())
}

/** Garante que um erro qualquer do banco vire uma AppException com mensagem amigável. */
fun Throwable.asDatabaseAppException(): AppException = when (this) {
    is AppException -> this
    is com.google.firebase.database.DatabaseException ->
        AppException("Erro ao acessar o banco de dados. Tente novamente.", this)
    else -> AppException("Não foi possível concluir a operação. Verifique sua conexão.", this)
}
