package com.nordtafl.features.profile.domain.model

import java.util.UUID

data class UserPreferences(
    val userId: UUID,
    val tema: String = "oscuro",
    val idioma: String = "es",
    val notificacionesPush: Boolean = true,
    val notificacionesEmail: Boolean = true,
    val mostrarElo: Boolean = true
)