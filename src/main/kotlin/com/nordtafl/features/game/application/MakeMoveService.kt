package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.*
import com.nordtafl.features.game.domain.port.`in`.FinishGameUseCase
import com.nordtafl.features.game.domain.port.`in`.MakeMoveUseCase
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.features.game.domain.port.out.MoveRepositoryPort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import com.nordtafl.shared.exception.ConflictException
import com.nordtafl.shared.exception.ResourceNotFoundException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class MakeMoveService(
    private val gameRepositoryPort: GameRepositoryPort,
    private val moveRepositoryPort: MoveRepositoryPort,
    private val systemOpponentPort: SystemOpponentPort,
    private val boardStateManager: BoardStateManager,
    private val finishGameUseCase: FinishGameUseCase
) : MakeMoveUseCase {

    private val log = LoggerFactory.getLogger(MakeMoveService::class.java)

    @Transactional
    override fun execute(gameId: UUID, jugadorId: UUID, origen: String, destino: String): MoveResult {
        log.debug("MAKE_MOVE: inicio - jugador={}, origen={}, destino={}", jugadorId, origen, destino)

        val game = gameRepositoryPort.findById(gameId)
            ?: throw ResourceNotFoundException("Partida no encontrada", "GAME_NOT_FOUND")

        if (game.estado != GameStatus.EN_CURSO) throw ConflictException("GAME_NOT_IN_PROGRESS", "Partida no en curso")

        validateTurn(game, jugadorId)
        validatePieceOwnership(game, origen)

        val validator = BoardValidator(game.tableroTamano)
        validator.validateMove(origen, destino)

        val nuevoNumeroMovimiento = game.movimientosTotal + 1
        val savedMove = saveMove(gameId, jugadorId, game.turnoActual, origen, destino, nuevoNumeroMovimiento)

        var tableroActualizado = boardStateManager.applyMove(
            board = game.tablero,
            origen = origen,
            destino = destino,
            bando = game.turnoActual
        )

        var updatedGame = game.copy(
            turnoActual = if (game.turnoActual == "defensor") "atacante" else "defensor",
            movimientosTotal = nuevoNumeroMovimiento,
            tablero = tableroActualizado
        )

        // --- LOG TEMPORAL DE DEBUG ---
        val reyIndex = tableroActualizado.indexOf("REY")
        val reyEnEsquina = BoardEvaluator.esReyEnEsquina(tableroActualizado, game.tableroTamano)

        log.info("DEBUG_END_GAME: tableroTamano={}, tableroSize={}, reyIndex={}, reyEnEsquina={}",
            game.tableroTamano, tableroActualizado.size, reyIndex, reyEnEsquina)
        // -----------------------------

        val gameEnd = BoardEvaluator.detectarFinDePartida(
            tableroActualizado, game.tableroTamano, game.jugadorDefensor, game.jugadorAtacante
        )

        log.info("DEBUG_END_GAME: gameEnd={}", gameEnd) // <-- Log extra para ver si devuelve null o el GameEnd

        if (gameEnd?.ganador != null) {
            gameRepositoryPort.save(updatedGame)
            val finalizada = finishGameUseCase.execute(gameId, gameEnd.ganador, gameEnd.bandoGanador)
            return MoveResult(
                playerMove = savedMove,
                botMove = null,
                tablero = tableroActualizado,
                estado = finalizada.estado.name,
                ganador = finalizada.ganador?.toString(),
                turnoActual = finalizada.turnoActual
            )
        }

        gameRepositoryPort.save(updatedGame)

        var botMove: Move? = null
        if (game.jugadorAtacante == systemOpponentPort.getSystemOpponentId() && updatedGame.turnoActual == "atacante") {
            log.debug("MAKE_MOVE: es turno del bot")
            val botResult = executeBotTurn(gameId, updatedGame)
            botMove = botResult.botMove
            updatedGame = botResult.updatedGame
        }

        log.info("DEBUG_RETURN: Entrando a rama NORMAL. Estado={}, Turno={}",
            updatedGame.estado.name, updatedGame.turnoActual)

        return MoveResult(
            playerMove = savedMove,
            botMove = botMove,
            tablero = updatedGame.tablero,
            estado = updatedGame.estado.name,
            ganador = updatedGame.ganador?.toString(),
            turnoActual = updatedGame.turnoActual
        )
    }

    private fun validateTurn(game: Game, jugadorId: UUID) {
        val esTurnoDefensor = game.turnoActual == "defensor" && game.jugadorDefensor == jugadorId
        val esTurnoAtacante = game.turnoActual == "atacante" && game.jugadorAtacante == jugadorId
        if (!esTurnoDefensor && !esTurnoAtacante) {
            throw ConflictException("NOT_YOUR_TURN", "No es tu turno")
        }
    }

    private fun validatePieceOwnership(game: Game, origen: String) {
        val index = BoardUtils.positionToIndex(origen, game.tableroTamano)
            ?: throw ConflictException("INVALID_POSITION", "Posición de origen inválida")

        val pieza = game.tablero.getOrNull(index) ?: "VACIO"
        val bandoEsperado = if (game.turnoActual == "defensor") "DEFENSOR" else "ATACANTE"
        val esPiezaDelBando = (pieza == bandoEsperado) || (pieza == "REY" && game.turnoActual == "defensor")

        if (!esPiezaDelBando) {
            throw ConflictException("NOT_YOUR_PIECE", "Esa no es tu pieza")
        }
    }

    private fun saveMove(
        gameId: UUID, jugadorId: UUID, bando: String,
        origen: String, destino: String, numero: Int
    ): Move {
        return moveRepositoryPort.save(Move(
            gameId = gameId,
            numeroMovimiento = numero,
            jugador = jugadorId,
            bando = bando,
            posicionOrigen = origen,
            posicionDestino = destino
        ))
    }

    private fun executeBotTurn(gameId: UUID, game: Game): BotTurnResult {
        val botMovePair = systemOpponentPort.generateMove(game.tablero, "atacante")
            ?: return BotTurnResult(game, null)

        val (botOrigen, botDestino) = botMovePair
        val botMoveNum = game.movimientosTotal + 1

        val botMove = moveRepositoryPort.save(Move(
            gameId = gameId,
            numeroMovimiento = botMoveNum,
            jugador = systemOpponentPort.getSystemOpponentId(),
            bando = "atacante",
            posicionOrigen = botOrigen,
            posicionDestino = botDestino
        ))

        val tableroConBot = boardStateManager.applyMove(
            board = game.tablero,
            origen = botOrigen,
            destino = botDestino,
            bando = "atacante"
        )

        var updatedGame = game.copy(
            turnoActual = "defensor",
            movimientosTotal = botMoveNum,
            tablero = tableroConBot
        )

        val gameEnd = BoardEvaluator.detectarFinDePartida(
            tableroConBot, game.tableroTamano, game.jugadorDefensor, game.jugadorAtacante
        )
        if (gameEnd?.ganador != null) {
            gameRepositoryPort.save(updatedGame)
            updatedGame = finishGameUseCase.execute(gameId, gameEnd.ganador, gameEnd.bandoGanador)
        } else {
            gameRepositoryPort.save(updatedGame)
        }

        return BotTurnResult(updatedGame, botMove)
    }

    private data class BotTurnResult(val updatedGame: Game, val botMove: Move?)
}