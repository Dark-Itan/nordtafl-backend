package com.nordtafl.features.profile.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "Estadísticas de juego del usuario")
data class UserStatsResponse(
    @field:Schema(description = "ID único del usuario", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val userId: String,

    @field:Schema(description = "Total de partidas jugadas", example = "42")
    val partidasTotales: Int,

    @field:Schema(description = "Victorias jugando como defensor", example = "15")
    val victoriasDefensor: Int,

    @field:Schema(description = "Victorias jugando como atacante", example = "12")
    val victoriasAtacante: Int,

    @field:Schema(description = "Derrotas jugando como defensor", example = "8")
    val derrotasDefensor: Int,

    @field:Schema(description = "Derrotas jugando como atacante", example = "7")
    val derrotasAtacante: Int,

    @field:Schema(description = "Total de movimientos realizados", example = "1250")
    val movimientosTotales: Int,

    @field:Schema(description = "Total de fichas capturadas", example = "85")
    val capturasTotales: Int,

    @field:Schema(description = "Tiempo total jugado en segundos", example = "36000")
    val tiempoJugadoSeg: Long
)