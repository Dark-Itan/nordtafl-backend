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

    private companion object {
        const val TABLERO_FIJO = 11
    }

    override fun execute(defensorId: UUID, tableroTamano: Int): Game {
        if (tableroTamano != TABLERO_FIJO) {
            log.warn("CREATE_GAME: tableroTamano={} ignorado; se fuerza {}x{}", tableroTamano, TABLERO_FIJO, TABLERO_FIJO)
        }
        val tableroInicial = BoardInitializer.initialize(TABLERO_FIJO)

        val atacantes = tableroInicial.count { it == "ATACANTE" }
        val defensores = tableroInicial.count { it == "DEFENSOR" }
        val reyes = tableroInicial.count { it == "REY" }
        log.debug("CREATE_GAME: atacantes={}, defensores={}, reyes={}", atacantes, defensores, reyes)

        val newGame = Game(
            jugadorDefensor = defensorId,
            jugadorAtacante = systemOpponentPort.getSystemOpponentId(),
            tableroTamano = TABLERO_FIJO,
            estado = GameStatus.EN_CURSO,
            turnoActual = "defensor",
            tablero = tableroInicial
        )
        return gameRepositoryPort.save(newGame)
    }
}