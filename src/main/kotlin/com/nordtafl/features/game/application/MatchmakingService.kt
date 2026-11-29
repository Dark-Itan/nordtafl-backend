package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameStatus
import com.nordtafl.features.game.domain.port.`in`.MatchmakingUseCase
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.features.game.domain.port.out.MatchmakingQueuePort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID
import com.nordtafl.features.game.domain.model.BoardInitializer

@Service
class MatchmakingService(
    private val queuePort: MatchmakingQueuePort,
    private val gameRepositoryPort: GameRepositoryPort,
    private val systemOpponentPort: SystemOpponentPort
) : MatchmakingUseCase {

    private val log = LoggerFactory.getLogger(MatchmakingService::class.java)

    @Transactional
    override fun findMatch(userId: UUID, elo: Int): Game? {
        val opponent = queuePort.findOpponent(elo, userId)

        if (opponent != null) {
            log.info("¡Match humano encontrado!")
            queuePort.removeFromQueue(opponent.userId)
            queuePort.removeFromQueue(userId)
            return createGame(opponent.userId, userId)
        }

        // Sin Thread.sleep. El front espera, el backend no duerme.
        log.info("No hay oponentes humanos. Creando partida contra el Sistema...")

        val systemId = systemOpponentPort.getSystemOpponentId()
        return createGame(userId, systemId)
    }

    private fun createGame(defensorId: UUID, atacanteId: UUID): Game {
        val newGame = Game(
            jugadorDefensor = defensorId,
            jugadorAtacante = atacanteId,
            estado = GameStatus.EN_CURSO,
            tableroTamano = 11,
            turnoActual = "defensor",
            tablero = BoardInitializer.initialize(11)
        )
        return gameRepositoryPort.save(newGame)
    }
}