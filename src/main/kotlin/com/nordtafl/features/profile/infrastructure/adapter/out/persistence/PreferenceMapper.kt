package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import com.nordtafl.features.profile.domain.model.UserPreferences
import org.springframework.stereotype.Component

@Component
class PreferenceMapper {
    fun toDomain(entity: PreferenceJpaEntity): UserPreferences {
        return UserPreferences(
            userId = entity.userId!!,
            tema = entity.tema,
            idioma = entity.idioma,
            notificacionesPush = entity.notificacionesPush,
            notificacionesEmail = entity.notificacionesEmail,
            mostrarElo = entity.mostrarElo
        )
    }

    fun toEntity(domain: UserPreferences, existingUser: com.nordtafl.features.user.infrastructure.adapter.out.persistence.UserJpaEntity? = null): PreferenceJpaEntity {
        return PreferenceJpaEntity(
            userId = domain.userId,
            user = existingUser,
            tema = domain.tema,
            idioma = domain.idioma,
            notificacionesPush = domain.notificacionesPush,
            notificacionesEmail = domain.notificacionesEmail,
            mostrarElo = domain.mostrarElo
        )
    }
}