package com.nordtafl.shared.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(description = "Información pública del usuario")
data class UserResponse(
    @field:Schema(description = "ID único del usuario (UUID v7)", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val id: String,

    @field:Schema(description = "Nombre completo del usuario", example = "Mariana López")
    val nombre: String,

    @field:Schema(description = "Correo electrónico", example = "mariana.lopez@nordtafl.com")
    val correo: String,

    @field:Schema(description = "Rol del usuario", example = "jugador", allowableValues = ["jugador", "admin"])
    val rol: String,

    @field:Schema(description = "Estado actual de la cuenta", example = "activo", allowableValues = ["pendiente_verificacion", "activo", "bloqueado", "eliminado"])
    val estado: String,

    @field:Schema(description = "Indica si el correo fue verificado", example = "true")
    val emailVerificado: Boolean,

    @field:Schema(description = "URL del avatar del usuario", example = "https://res.cloudinary.com/nordtafl/image/upload/v123/avatar.jpg", nullable = true)
    val avatarUrl: String?,

    @field:Schema(description = "Fecha y hora del último acceso", example = "2026-11-27T01:56:09.380Z", nullable = true)
    val ultimoAcceso: Instant?,

    @field:Schema(description = "Fecha y hora de creación de la cuenta", example = "2026-11-20T15:30:00.000Z", nullable = true)
    val creadoEn: Instant?
)