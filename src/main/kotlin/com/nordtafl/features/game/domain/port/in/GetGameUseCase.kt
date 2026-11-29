package com.nordtafl.features.game.domain.port.`in`

import java.util.UUID

data class GameDetailsResult(
    val id: String,
    val jugadorDefensor: String,
    val jugadorAtacante: String?,
    val estado: String,
    val turnoActual: String,
    val tableroTamano: Int,
    val tablero: List<String>
)

interface GetGameUseCase {
    fun execute(gameId: String, userId: UUID): GameDetailsResult
}