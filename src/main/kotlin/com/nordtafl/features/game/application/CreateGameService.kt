package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.BoardInitializer
import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameStatus
import com.nordtafl.features.game.domain.port.`in`.CreateGameUseCase
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class CreateGameService(
    private val gameRepositoryPort: GameRepositoryPort,
    private val systemOpponentPort: SystemOpponentPort
) : CreateGameUseCase {

    private val log = LoggerFactory.getLogger(CreateGameService::class.java)

    override fun execute(defensorId: UUID, tableroTamano: Int): Game {
        val tableroInicial = BoardInitializer.initialize(tableroTamano)

        val atacantes = tableroInicial.count { it == "ATACANTE" }
        val defensores = tableroInicial.count { it == "DEFENSOR" }
        val reyes = tableroInicial.count { it == "REY" }
        log.debug("CREATE_GAME: atacantes={}, defensores={}, reyes={}", atacantes, defensores, reyes)

        val newGame = Game(
            jugadorDefensor = defensorId,
            jugadorAtacante = systemOpponentPort.getSystemOpponentId(),
            tableroTamano = tableroTamano,
            estado = GameStatus.EN_CURSO,
            turnoActual = "defensor",
            tablero = tableroInicial
        )
        return gameRepositoryPort.save(newGame)
    }
}