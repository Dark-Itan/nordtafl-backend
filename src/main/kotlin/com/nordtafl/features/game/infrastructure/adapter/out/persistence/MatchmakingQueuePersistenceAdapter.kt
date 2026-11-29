package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.port.out.MatchmakingQueuePort
import com.nordtafl.features.game.domain.port.out.QueueEntry
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class MatchmakingQueuePersistenceAdapter(
    private val jpaRepository: MatchmakingQueueJpaRepository
) : MatchmakingQueuePort {

    override fun addToQueue(userId: UUID, elo: Int) {
        val existing = jpaRepository.findByUserId(userId)

        if (existing != null) {
            existing.elo = elo
            jpaRepository.save(existing)
        } else {
            jpaRepository.save(MatchmakingQueueJpaEntity(userId = userId, elo = elo))
        }
    }

    override fun removeFromQueue(userId: UUID) {
        jpaRepository.deleteByUserId(userId)
    }

    override fun findOpponent(elo: Int, excludedUserId: UUID): QueueEntry? {
        val opponent = jpaRepository.findOpponent(excludedUserId, elo - 200, elo + 200)
        return opponent?.let {
            QueueEntry(id = it.id!!, userId = it.userId, elo = it.elo)
        }
    }
}