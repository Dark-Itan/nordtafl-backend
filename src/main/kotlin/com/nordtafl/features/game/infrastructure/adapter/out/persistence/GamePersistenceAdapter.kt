package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class GamePersistenceAdapter(
    private val jpaRepository: GameJpaRepository,
    private val mapper: GameMapper
) : GameRepositoryPort {

    override fun save(game: Game): Game {
        val entity = mapper.toEntity(game)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }

    // <-- Agrega este método
    override fun findById(id: UUID): Game? {
        return jpaRepository.findById(id).map { mapper.toDomain(it) }.orElse(null)
    }
}