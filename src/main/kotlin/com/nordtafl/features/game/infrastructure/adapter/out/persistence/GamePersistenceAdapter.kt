package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameHistoryEntry
import com.nordtafl.features.game.domain.port.out.GameHistoryRepositoryPort
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class GamePersistenceAdapter(
    private val jpaRepository: GameJpaRepository,
    private val mapper: GameMapper
) : GameRepositoryPort, GameHistoryRepositoryPort {

    override fun save(game: Game): Game {
        val entity = mapper.toEntity(game)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }

    // <-- Agrega este método
    override fun findById(id: UUID): Game? {
        return jpaRepository.findById(id).map { mapper.toDomain(it) }.orElse(null)
    }

    override fun findHistoryByUserId(userId: UUID, limit: Int): List<GameHistoryEntry> {
        return jpaRepository.findFinishedByUser(userId, PageRequest.of(0, limit.coerceIn(1, 100)))
            .map { entity ->
                GameHistoryEntry(
                    id = entity.id!!,
                    oponenteId = if (entity.jugadorDefensor == userId) {
                        entity.jugadorAtacante
                    } else {
                        entity.jugadorDefensor
                    },
                    resultado = if (entity.ganador == userId) "VICTORIA" else "DERROTA",
                    fecha = entity.createdAt!!,
                    eloCambio = null
                )
            }
    }
}