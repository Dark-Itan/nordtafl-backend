package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface MatchmakingQueueJpaRepository : JpaRepository<MatchmakingQueueJpaEntity, UUID> {
    // Buscamos a alguien en la cola con un ELO cercano (+/- 200) y que no seamos nosotros
    @Query("SELECT m FROM MatchmakingQueueJpaEntity m WHERE m.userId != :excludedId AND m.elo BETWEEN :minElo AND :maxElo ORDER BY m.enColaDesde ASC LIMIT 1")
    fun findOpponent(@Param("excludedId") excludedId: UUID, @Param("minElo") minElo: Int, @Param("maxElo") maxElo: Int): MatchmakingQueueJpaEntity?
    fun deleteByUserId(userId: UUID)
    fun findByUserId(userId: UUID): MatchmakingQueueJpaEntity?
}