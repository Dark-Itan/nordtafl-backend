package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MoveJpaRepository : JpaRepository<MoveJpaEntity, UUID> {
    fun findByGameIdOrderByNumeroMovimientoAsc(gameId: UUID): List<MoveJpaEntity>
    fun deleteByGameIdIn(gameIds: List<UUID>)
}