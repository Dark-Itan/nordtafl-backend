package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Respuesta con las preferencias del usuario")
data class PreferencesResponse(
    @field:Schema(description = "Tema de la interfaz", example = "oscuro")
    val tema: String,

    @field:Schema(description = "Idioma de la interfaz", example = "es")
    val idioma: String,

    @field:Schema(description = "Notificaciones push activadas", example = "true")
    val notificacionesPush: Boolean,

    @field:Schema(description = "Notificaciones por correo activadas", example = "true")
    val notificacionesEmail: Boolean,

    @field:Schema(description = "Mostrar ELO en el perfil público", example = "true")
    val mostrarElo: Boolean
)

@Schema(description = "Respuesta al subir un avatar")
data class UploadAvatarResponse(
    @field:Schema(description = "URL pública del avatar subido", example = "https://res.cloudinary.com/nordtafl/image/upload/v123/avatar.jpg")
    val avatarUrl: String,

    @field:Schema(description = "Mensaje informativo", example = "Avatar actualizado correctamente.")
    val mensaje: String
)