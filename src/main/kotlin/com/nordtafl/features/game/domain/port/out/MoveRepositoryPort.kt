package com.nordtafl.features.game.domain.port.out

import com.nordtafl.features.game.domain.model.Move
import java.util.UUID

interface MoveRepositoryPort {
    fun save(move: Move): Move
    fun findByGameId(gameId: UUID): List<Move>
}