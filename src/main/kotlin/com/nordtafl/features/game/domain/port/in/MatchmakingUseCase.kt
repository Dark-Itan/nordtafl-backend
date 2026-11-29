package com.nordtafl.features.game.domain.port.`in`

import com.nordtafl.features.game.domain.model.Game
import java.util.UUID

interface MatchmakingUseCase {
    fun findMatch(userId: UUID, elo: Int): Game?
}