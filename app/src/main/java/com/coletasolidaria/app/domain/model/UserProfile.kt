package com.coletasolidaria.app.domain.model

/**
 * Tipo de usuário do sistema. O nome da constante é o valor salvo no Firebase
 * (users/{uid}/type) e usado nas regras de segurança do banco.
 */
enum class UserType(val label: String) {
    RESIDENT("Morador"),
    COLLECTOR("Catador");

    companion object {
        fun fromName(name: String?): UserType? = entries.firstOrNull { it.name == name }
    }
}

data class UserProfile(
    val uid: String = "",
    val name: String,
    val email: String,
    val type: UserType,
    // Morador
    val address: String = "",
    val neighborhood: String = "",
    val complement: String = "",
    // Catador
    val cooperative: String = "",
    val region: String = "",
    val materials: List<MaterialType> = emptyList()
) {
    val firstName: String
        get() = name.trim().substringBefore(" ")
}

/** "Maria Souza" -> "Maria S." */
fun shortPersonName(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts.first()
        else -> "${parts.first()} ${parts.last().first()}."
    }
}

/** "Maria Souza" -> "MS" */
fun personInitials(fullName: String): String {
    val parts = fullName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts.first().take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}
