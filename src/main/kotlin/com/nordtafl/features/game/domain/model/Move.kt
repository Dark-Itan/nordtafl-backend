package com.nordtafl.features.game.domain.model

import java.util.UUID

data class Move(
    val id: UUID? = null,
    val gameId: UUID,
    val numeroMovimiento: Int,
    val jugador: UUID,
    val bando: String,
    val posicionOrigen: String,
    val posicionDestino: String,
    val fueCaptura: Boolean = false,
    val fichasCapturadas: Int = 0
)