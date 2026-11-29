package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

@Schema(description = "Datos para actualizar el perfil del usuario")
data class UpdateProfileRequest(
    @field:Schema(
        description = "Nuevo nombre del usuario",
        example = "Mariana López",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 2, max = 100, message = "El nombre debe tener entre 2 y 100 caracteres")
    @field:Pattern(
        regexp = "^[a-zA-ZáéíóúÁÉÍÓÚñÑ\\s]+$",
        message = "El nombre solo puede contener letras y espacios"
    )
    val nombre: String
)