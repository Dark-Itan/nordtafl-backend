package com.nordtafl.features.game.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Detalles completos de una partida")
data class GameDetailsResponse(
    @field:Schema(description = "ID de la partida", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val id: String,

    @field:Schema(description = "ID del jugador defensor", example = "0192f8a3-...")
    val jugadorDefensor: String,

    @field:Schema(description = "ID del jugador atacante", example = "0192f8a3-...", nullable = true)
    val jugadorAtacante: String?,

    @field:Schema(description = "Estado de la partida", example = "en_curso")
    val estado: String,

    @field:Schema(description = "Turno actual", example = "defensor")
    val turnoActual: String,

    @field:Schema(description = "Tamaño del tablero", example = "11")
    val tableroTamano: Int,

    @field:Schema(description = "Representación del tablero como array de strings", example = "[\"D.........\", \"..........\", ...]")
    val tablero: List<String>
)