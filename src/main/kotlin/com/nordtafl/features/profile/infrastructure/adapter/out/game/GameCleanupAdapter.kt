package com.nordtafl.features.profile.infrastructure.adapter.out.game

import com.nordtafl.features.game.infrastructure.adapter.out.persistence.GameJpaRepository
import com.nordtafl.features.game.infrastructure.adapter.out.persistence.MoveJpaRepository
import com.nordtafl.features.profile.domain.port.out.GameCleanupPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class GameCleanupAdapter(
    private val gameJpaRepository: GameJpaRepository,
    private val moveJpaRepository: MoveJpaRepository
) : GameCleanupPort {

    private val log = LoggerFactory.getLogger(GameCleanupAdapter::class.java)

    override fun deleteAllByUserId(userId: UUID) {
        log.info("Borrando partidas y movimientos del usuario: $userId")

        // 1. Buscar todas las partidas del usuario
        val games = gameJpaRepository.findByJugadorDefensorOrJugadorAtacante(userId, userId)
        val gameIds = games.mapNotNull { it.id }

        // 2. Borrar movimientos de esas partidas
        if (gameIds.isNotEmpty()) {
            moveJpaRepository.deleteByGameIdIn(gameIds)
            log.debug("Borrados movimientos de ${gameIds.size} partidas")
        }

        // 3. Borrar las partidas
        gameJpaRepository.deleteAll(games)
        log.debug("Borradas ${games.size} partidas")
    }
}