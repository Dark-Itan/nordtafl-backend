package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern

@Schema(description = "Datos para actualizar las preferencias del usuario")
data class UpdatePreferencesRequest(
    @field:Schema(
        description = "Tema de la interfaz",
        example = "oscuro",
        allowableValues = ["oscuro", "claro", "auto"],
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @field:NotBlank(message = "El tema es obligatorio")
    @field:Pattern(regexp = "^(oscuro|claro|auto)$", message = "El tema debe ser oscuro, claro o auto")
    val tema: String,

    @field:Schema(
        description = "Idioma de la interfaz",
        example = "es",
        allowableValues = ["es", "en"],
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @field:NotBlank(message = "El idioma es obligatorio")
    @field:Pattern(regexp = "^(es|en)$", message = "El idioma debe ser es o en")
    val idioma: String,

    @field:Schema(description = "Recibir notificaciones push", example = "true")
    val notificacionesPush: Boolean,

    @field:Schema(description = "Recibir notificaciones por correo electrónico", example = "true")
    val notificacionesEmail: Boolean,

    @field:Schema(description = "Mostrar el ELO en el perfil público", example = "true")
    val mostrarElo: Boolean
)