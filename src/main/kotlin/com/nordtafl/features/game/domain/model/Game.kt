package com.nordtafl.features.game.domain.model

import java.util.UUID

data class Game(
    val id: UUID? = null,
    val jugadorDefensor: UUID,
    val jugadorAtacante: UUID? = null,
    val estado: GameStatus = GameStatus.ESPERANDO,
    val tableroTamano: Int = 11,
    val turnoActual: String = "defensor",
    val movimientosTotal: Int = 0,
    val ganador: UUID? = null,
    val bandoGanador: String? = null,
    val tablero: List<String> = emptyList()
)