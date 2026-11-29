package com.nordtafl.features.game.domain.port.out

import java.util.UUID

interface SystemOpponentPort {
    // El Bot genera un movimiento válido dado el estado del tablero
    fun generateMove(board: List<String>, bando: String): Pair<String, String>?

    // Devuelve el UUID del Bot (para las partidas contra el Sistema)
    fun getSystemOpponentId(): UUID
}