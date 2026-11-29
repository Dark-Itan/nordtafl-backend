package com.nordtafl.features.game.domain.port.`in`

import com.nordtafl.features.game.domain.model.MoveResult
import java.util.UUID

interface MakeMoveUseCase {
    fun execute(
        gameId: UUID,
        jugadorId: UUID,
        origen: String,
        destino: String
    ): MoveResult
}