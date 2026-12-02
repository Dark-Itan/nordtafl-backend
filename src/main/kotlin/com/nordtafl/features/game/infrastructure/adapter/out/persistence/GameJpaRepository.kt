package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface GameJpaRepository : JpaRepository<GameJpaEntity, UUID> {
    fun findByJugadorDefensorOrJugadorAtacante(jugadorDefensor: UUID, jugadorAtacante: UUID): List<GameJpaEntity>

    @Query(
        """
        SELECT g FROM GameJpaEntity g
        WHERE g.estado = 'finalizada'
          AND (g.jugadorDefensor = :userId OR g.jugadorAtacante = :userId)
        ORDER BY g.createdAt DESC
        """
    )
    fun findFinishedByUser(
        @Param("userId") userId: UUID,
        pageable: Pageable
    ): List<GameJpaEntity>
}