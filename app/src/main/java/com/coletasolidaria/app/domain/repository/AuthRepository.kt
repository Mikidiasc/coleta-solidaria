package com.coletasolidaria.app.domain.repository

import com.coletasolidaria.app.domain.model.UserProfile

interface AuthRepository {

    /** UID do usuário autenticado, ou null se ninguém estiver logado. */
    val currentUserId: String?

    /** Autentica e devolve o perfil salvo em users/{uid}. */
    suspend fun signIn(email: String, password: String): UserProfile

    /** Cria a conta no Firebase Auth e salva o perfil em users/{uid}. */
    suspend fun signUp(password: String, profile: UserProfile): UserProfile

    /** Perfil do usuário logado (com cache em memória). */
    suspend fun getCurrentProfile(): UserProfile?

    suspend fun sendPasswordReset(email: String)

    fun signOut()
}
