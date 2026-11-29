package com.nordtafl.features.game.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank

@Schema(description = "Datos para crear una nueva partida")
data class CreateGameRequest(
    @field:Schema(
        description = "Tamaño del tablero (7, 9, 11 o 13)",
        example = "11",
        allowableValues = ["7", "9", "11", "13"],
        defaultValue = "11"
    )
    @field:Min(value = 7, message = "El tablero mínimo es de 7x7")
    @field:Max(value = 13, message = "El tablero máximo es de 13x13")
    val tableroTamano: Int = 11
)

@Schema(description = "Datos para realizar un movimiento en la partida")
data class MoveRequest(
    @field:Schema(
        description = "Posición de origen de la ficha (ej. A1, K11)",
        example = "A1",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @field:NotBlank(message = "La posicion de origen es obligatoria")
    val origen: String,

    @field:Schema(
        description = "Posición de destino de la ficha (ej. A2, K10)",
        example = "A2",
        requiredMode = Schema.RequiredMode.REQUIRED
    )
    @field:NotBlank(message = "La posicion de destino es obligatoria")
    val destino: String
)