package com.nordtafl.features.game.domain.port.`in`

import com.nordtafl.features.game.domain.model.Game
import java.util.UUID

interface JoinGameUseCase {
    fun execute(gameId: UUID, atacanteId: UUID): Game
}