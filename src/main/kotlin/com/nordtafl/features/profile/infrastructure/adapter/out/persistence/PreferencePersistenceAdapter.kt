package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import com.nordtafl.features.user.infrastructure.adapter.out.persistence.UserJpaRepository
import com.nordtafl.features.profile.domain.model.UserPreferences
import com.nordtafl.features.profile.domain.port.out.ProfileRepositoryPort
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class PreferencePersistenceAdapter(
    private val jpaRepository: PreferenceJpaRepository,
    private val userJpaRepository: UserJpaRepository,
    private val mapper: PreferenceMapper
) : ProfileRepositoryPort {

    override fun findByUserId(userId: UUID): UserPreferences? {
        return jpaRepository.findById(userId).map { mapper.toDomain(it) }.orElse(null)
    }

    override fun save(preferences: UserPreferences): UserPreferences {
        // Buscamos si el usuario ya existe para hacer la relación
        val userEntity = userJpaRepository.findById(preferences.userId).orElseThrow {
            RuntimeException("Usuario no encontrado")
        }

        val entity = mapper.toEntity(preferences, userEntity)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }
}