package com.nordtafl.features.game.domain.port.out

import com.nordtafl.features.game.domain.model.GameHistoryEntry
import java.util.UUID

interface GameHistoryRepositoryPort {
    fun findHistoryByUserId(userId: UUID, limit: Int): List<GameHistoryEntry>
}
