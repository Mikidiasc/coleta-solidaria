package com.coletasolidaria.app.data.dto

import com.coletasolidaria.app.domain.model.MaterialType
import com.coletasolidaria.app.domain.model.UserProfile
import com.coletasolidaria.app.domain.model.UserType

/**
 * Formato salvo em users/{uid} no Realtime Database.
 * Propriedades `var` com valor padrão: o Firebase precisa de construtor vazio e setters.
 */
data class UserProfileDto(
    var uid: String = "",
    var name: String = "",
    var email: String = "",
    var type: String = "",
    var address: String = "",
    var neighborhood: String = "",
    var complement: String = "",
    var cooperative: String = "",
    var region: String = "",
    var materials: List<String> = emptyList(),
    var createdAt: Long = 0L
)

fun UserProfile.toDto(createdAt: Long = System.currentTimeMillis()) = UserProfileDto(
    uid = uid,
    name = name,
    email = email,
    type = type.name,
    address = address,
    neighborhood = neighborhood,
    complement = complement,
    cooperative = cooperative,
    region = region,
    materials = materials.map { it.name },
    createdAt = createdAt
)

fun UserProfileDto.toDomain(fallbackUid: String): UserProfile? {
    val userType = UserType.fromName(type) ?: return null
    return UserProfile(
        uid = uid.ifBlank { fallbackUid },
        name = name,
        email = email,
        type = userType,
        address = address,
        neighborhood = neighborhood,
        complement = complement,
        cooperative = cooperative,
        region = region,
        materials = materials.mapNotNull { MaterialType.fromName(it) }
    )
}
