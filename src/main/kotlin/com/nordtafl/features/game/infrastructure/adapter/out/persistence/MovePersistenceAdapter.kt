package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.Move
import com.nordtafl.features.game.domain.port.out.MoveRepositoryPort
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class MovePersistenceAdapter(
    private val jpaRepository: MoveJpaRepository,
    private val mapper: MoveMapper
) : MoveRepositoryPort {

    override fun save(move: Move): Move {
        val entity = mapper.toEntity(move)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }

    // NUEVO MÉTODO
    override fun findByGameId(gameId: UUID): List<Move> {
        return jpaRepository.findByGameIdOrderByNumeroMovimientoAsc(gameId)
            .map { mapper.toDomain(it) }
    }
}