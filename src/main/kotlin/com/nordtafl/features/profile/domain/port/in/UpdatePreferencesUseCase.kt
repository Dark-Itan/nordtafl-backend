package com.nordtafl.features.profile.domain.port.`in`

import com.nordtafl.features.profile.domain.model.UserPreferences
import java.util.UUID

interface UpdatePreferencesUseCase {
    fun execute(userId: UUID, tema: String, idioma: String, notificacionesPush: Boolean, notificacionesEmail: Boolean, mostrarElo: Boolean): UserPreferences
}