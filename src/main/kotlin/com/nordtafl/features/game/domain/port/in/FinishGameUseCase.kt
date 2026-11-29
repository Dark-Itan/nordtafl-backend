package com.nordtafl.features.game.domain.port.`in`

import com.nordtafl.features.game.domain.model.Game
import java.util.UUID

interface FinishGameUseCase {
    fun execute(gameId: UUID, ganadorId: UUID, bandoGanador: String): Game
}