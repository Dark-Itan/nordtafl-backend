package com.nordtafl.features.game.domain.port.`in`

import java.time.Instant
import java.util.UUID

data class GameHistoryResult(
    val id: UUID,
    val oponenteNombre: String,
    val resultado: String,
    val fecha: Instant,
    val eloCambio: Int?
)

interface GetGameHistoryUseCase {
    fun execute(userId: UUID, limit: Int): List<GameHistoryResult>
}
