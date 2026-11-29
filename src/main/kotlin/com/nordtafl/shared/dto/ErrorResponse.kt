package com.nordtafl.shared.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant

@Schema(
    name = "ErrorResponse",
    description = "Estructura estandarizada para respuestas de error (Problem Details)."
)
data class ErrorResponse(
    @field:Schema(description = "URI que identifica el tipo de error")
    val type: String,

    @field:Schema(description = "Título legible del error")
    val title: String,

    @field:Schema(description = "Código de estado HTTP")
    val status: Int,

    @field:Schema(description = "Descripción detallada del error")
    val detail: String,

    @field:Schema(description = "Ruta del endpoint que generó el error")
    val instance: String,

    @field:Schema(description = "Código interno de error de NordTafl")
    val code: String,

    @field:Schema(description = "Fecha y hora en que ocurrió el error")
    val timestamp: Instant,

    @field:Schema(description = "ID único de correlación para trazabilidad")
    val correlationId: String
)