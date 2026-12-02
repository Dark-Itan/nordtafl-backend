package com.nordtafl.features.game.infrastructure.adapter.`in`.rest.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Respuesta con la información básica de una partida")
data class GameResponse(
    @field:Schema(description = "ID único de la partida", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val id: UUID,

    @field:Schema(description = "ID del jugador defensor", example = "0192f8a3-1111-2222-3333-444455556666")
    val jugadorDefensor: UUID,

    @field:Schema(description = "Estado actual de la partida", example = "en_curso", allowableValues = ["esperando", "en_curso", "finalizada", "abandonada"])
    val estado: String,

    @field:Schema(description = "Tamaño del tablero", example = "11", allowableValues = ["7", "9", "11", "13"])
    val tableroTamano: Int,

    @field:Schema(description = "Turno actual", example = "defensor", allowableValues = ["defensor", "atacante"])
    val turnoActual: String
)

@Schema(description = "Respuesta con el detalle de un movimiento")
data class MoveResponse(
    @field:Schema(description = "ID único del movimiento", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val id: UUID,

    @field:Schema(description = "Número secuencial del movimiento", example = "1")
    val numeroMovimiento: Int,

    @field:Schema(description = "Bando que realizó el movimiento", example = "defensor")
    val bando: String,

    @field:Schema(description = "Posición de origen", example = "A1")
    val origen: String,

    @field:Schema(description = "Posición de destino", example = "A2")
    val destino: String,

    @field:Schema(description = "Estado del tablero tras el movimiento", example = "[\"D.........\", \"..........\"]")
    val tablero: List<String>,

    @field:Schema(description = "Movimiento realizado por el bot (si aplica)", nullable = true)
    val botMove: BotMoveResponse? = null,

    @field:Schema(description = "Estado de la partida", example = "en_curso")
    val estado: String,

    @field:Schema(description = "ID del ganador (si la partida terminó)", example = "0192f8a3-1111-2222-3333-444455556666", nullable = true)
    val ganador: String?,

    @field:Schema(description = "Turno actual", example = "atacante")
    val turnoActual: String
)

@Schema(description = "Movimiento realizado por el bot")
data class BotMoveResponse(
    @field:Schema(description = "Posición de origen del bot", example = "K11")
    val origen: String,

    @field:Schema(description = "Posición de destino del bot", example = "K10")
    val destino: String
)

@Schema(description = "Entrada del historial de partidas de un jugador")
data class GameHistoryResponse(
    @field:Schema(description = "ID único de la partida", example = "0192f8a3-7b1c-7c9a-8b2e-4f5d6e7a8b9c")
    val id: UUID,

    @field:Schema(description = "Nombre del oponente", example = "Sistema (Bot)")
    val oponenteNombre: String,

    @field:Schema(
        description = "Resultado desde la perspectiva del jugador",
        example = "VICTORIA",
        allowableValues = ["VICTORIA", "DERROTA"]
    )
    val resultado: String,

    @field:Schema(description = "Fecha de la partida", example = "2026-11-30T05:23:56Z")
    val fecha: Instant,

    @field:Schema(description = "Cambio de ELO (no disponible aún)", nullable = true)
    val eloCambio: Int? = null
)