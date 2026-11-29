package com.nordtafl.features.game.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Respuesta del matchmaking")
data class MatchmakingResponse(
    @field:Schema(description = "Mensaje de estado", example = "En cola de espera...")
    val mensaje: String?,

    @field:Schema(description = "Partida encontrada (si aplica)", nullable = true)
    val game: GameResponse? // Usamos el GameResponse que ya tienes
)