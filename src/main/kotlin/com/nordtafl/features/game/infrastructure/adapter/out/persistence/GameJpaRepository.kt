package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface GameJpaRepository : JpaRepository<GameJpaEntity, UUID> {
    fun findByJugadorDefensorOrJugadorAtacante(jugadorDefensor: UUID, jugadorAtacante: UUID): List<GameJpaEntity>
}