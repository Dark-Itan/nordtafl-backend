package com.nordtafl.features.game.domain.port.out

import java.util.UUID

data class QueueEntry(
    val id: UUID,
    val userId: UUID,
    val elo: Int
)

interface MatchmakingQueuePort {
    fun addToQueue(userId: UUID, elo: Int)
    fun removeFromQueue(userId: UUID)
    fun findOpponent(elo: Int, excludedUserId: UUID): QueueEntry?
}