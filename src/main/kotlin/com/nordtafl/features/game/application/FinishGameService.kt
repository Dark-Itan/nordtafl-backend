package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.EloRating
import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameStatus
import com.nordtafl.features.game.domain.model.ResultadoPartida
import com.nordtafl.features.game.domain.port.`in`.FinishGameUseCase
import com.nordtafl.features.game.domain.port.out.EloRepositoryPort
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class FinishGameService(
    private val gameRepositoryPort: GameRepositoryPort,
    private val eloRepositoryPort: EloRepositoryPort
) : FinishGameUseCase {

    @Transactional
    override fun execute(gameId: UUID, ganadorId: UUID, bandoGanador: String): Game {
        val game = gameRepositoryPort.findById(gameId)
            ?: throw ResourceNotFoundException("GAME_NOT_FOUND", "Partida no encontrada")

        val updatedGame = game.copy(
            estado = GameStatus.FINALIZADA,
            ganador = ganadorId,
            bandoGanador = bandoGanador
        )
        gameRepositoryPort.save(updatedGame)

        val defensorId = game.jugadorDefensor
        val atacanteId = game.jugadorAtacante
        if (defensorId != null && atacanteId != null) {
            val perdedorId = if (ganadorId == defensorId) atacanteId else defensorId

            val eloGanador = eloRepositoryPort.findByUserId(ganadorId) ?: EloRating(userId = ganadorId)
            val eloPerdedor = eloRepositoryPort.findByUserId(perdedorId) ?: EloRating(userId = perdedorId)

            val nuevoEloGanador = eloGanador.calcularNuevoElo(eloPerdedor.elo, ResultadoPartida.VICTORIA)
            val nuevoEloPerdedor = eloPerdedor.calcularNuevoElo(eloGanador.elo, ResultadoPartida.DERROTA)

            eloRepositoryPort.saveAll(
                listOf(
                    eloGanador.conResultado(ResultadoPartida.VICTORIA, nuevoEloGanador),
                    eloPerdedor.conResultado(ResultadoPartida.DERROTA, nuevoEloPerdedor)
                )
            )
        }

        return updatedGame
    }
}