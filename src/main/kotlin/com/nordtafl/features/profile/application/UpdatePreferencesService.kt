package com.nordtafl.features.profile.application

import com.nordtafl.features.profile.domain.model.UserPreferences
import com.nordtafl.features.profile.domain.port.`in`.UpdatePreferencesUseCase
import com.nordtafl.features.profile.domain.port.out.ProfileRepositoryPort
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class UpdatePreferencesService(
    private val repositoryPort: ProfileRepositoryPort
) : UpdatePreferencesUseCase {
    override fun execute(
        userId: UUID, tema: String, idioma: String,
        notificacionesPush: Boolean, notificacionesEmail: Boolean, mostrarElo: Boolean
    ): UserPreferences {
        val preferences = UserPreferences(
            userId = userId, tema = tema, idioma = idioma,
            notificacionesPush = notificacionesPush,
            notificacionesEmail = notificacionesEmail,
            mostrarElo = mostrarElo
        )
        return repositoryPort.save(preferences)
    }
}