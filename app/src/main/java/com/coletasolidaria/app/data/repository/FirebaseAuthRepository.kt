package com.coletasolidaria.app.data.repository

import com.coletasolidaria.app.data.dto.UserProfileDto
import com.coletasolidaria.app.data.dto.toDomain
import com.coletasolidaria.app.data.dto.toDto
import com.coletasolidaria.app.data.firebase.AppException
import com.coletasolidaria.app.data.firebase.awaitTask
import com.coletasolidaria.app.domain.model.UserProfile
import com.coletasolidaria.app.domain.repository.AuthRepository
import com.google.firebase.Firebase
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.auth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.database
import kotlinx.coroutines.CancellationException

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val database: FirebaseDatabase = Firebase.database
) : AuthRepository {

    private fun usersRef() = database.reference.child(USERS_NODE)

    override val currentUserId: String?
        get() = auth.currentUser?.uid

    override suspend fun signIn(email: String, password: String): UserProfile {
        val result = try {
            auth.signInWithEmailAndPassword(email.trim(), password).awaitTask()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AppException(mapAuthError(e), e)
        }

        val uid = result.user?.uid ?: throw AppException("Não foi possível entrar. Tente novamente.")
        val loadedProfile: UserProfile? = try {
            fetchProfile(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            auth.signOut()
            throw AppException("Não foi possível carregar seu perfil. Verifique sua conexão.", e)
        }

        val profile: UserProfile = loadedProfile ?: run {
            auth.signOut()
            throw AppException("Perfil não encontrado para esta conta. Faça o cadastro novamente.")
        }

        cachedProfile = profile
        return profile
    }

    override suspend fun signUp(password: String, profile: UserProfile): UserProfile {
        val email = profile.email.trim()
        val result = try {
            auth.createUserWithEmailAndPassword(email, password).awaitTask()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AppException(mapAuthError(e), e)
        }

        val user = result.user ?: throw AppException("Não foi possível criar a conta. Tente novamente.")
        val savedProfile = profile.copy(uid = user.uid, email = email)

        try {
            usersRef().child(user.uid).setValue(savedProfile.toDto()).awaitTask()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sem perfil o usuário não consegue usar o app: desfaz a conta criada.
            runCatching { user.delete() }
            auth.signOut()
            throw AppException("Não foi possível salvar seu perfil. Tente novamente.", e)
        }

        cachedProfile = savedProfile
        return savedProfile
    }

    override suspend fun getCurrentProfile(): UserProfile? {
        val uid = currentUserId ?: return null
        cachedProfile?.takeIf { it.uid == uid }?.let { return it }
        return fetchProfile(uid)?.also { cachedProfile = it }
    }

    override suspend fun sendPasswordReset(email: String) {
        try {
            auth.sendPasswordResetEmail(email.trim()).awaitTask()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            throw AppException(mapAuthError(e), e)
        }
    }

    override fun signOut() {
        cachedProfile = null
        auth.signOut()
    }

    private suspend fun fetchProfile(uid: String): UserProfile? {
        val snapshot = usersRef().child(uid).get().awaitTask()
        return snapshot.getValue(UserProfileDto::class.java)?.toDomain(fallbackUid = uid)
    }

    private fun mapAuthError(e: Exception): String = when (e) {
        is FirebaseAuthUserCollisionException -> "Este e-mail já está cadastrado."
        is FirebaseAuthWeakPasswordException -> "Senha fraca. Use pelo menos 6 caracteres."
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> "E-mail ou senha inválidos."
        is FirebaseNetworkException -> "Sem conexão com a internet."
        is FirebaseTooManyRequestsException -> "Muitas tentativas. Aguarde um pouco e tente novamente."
        else -> "Não foi possível concluir. Tente novamente."
    }

    companion object {
        const val USERS_NODE = "users"

        /** Cache do perfil logado, compartilhado entre as instâncias do repositório. */
        @Volatile
        private var cachedProfile: UserProfile? = null
    }
}
