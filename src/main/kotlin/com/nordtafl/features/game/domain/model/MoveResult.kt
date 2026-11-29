package com.nordtafl.features.game.domain.model

data class MoveResult(
    val playerMove: Move,
    val botMove: Move? = null,
    val tablero: List<String>,
    val estado: String,
    val ganador: String?,
    val turnoActual: String
)