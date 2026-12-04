package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.port.`in`.GetGameUseCase
import com.nordtafl.features.game.domain.port.`in`.GameDetailsResult
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.shared.exception.ForbiddenException
import com.nordtafl.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetGameService(
    private val gameRepository: GameRepositoryPort
) : GetGameUseCase {

    override fun execute(gameId: UUID, userId: UUID): GameDetailsResult {
        val game = gameRepository.findById(gameId)
            ?: throw ResourceNotFoundException("GAME_NOT_FOUND", "Partida no encontrada")

        if (game.jugadorDefensor != userId && game.jugadorAtacante != userId) {
            throw ForbiddenException("No tienes permiso para ver esta partida", "NOT_PART_OF_GAME")
        }

        return GameDetailsResult(
            id = game.id.toString(),
            jugadorDefensor = game.jugadorDefensor.toString(),
            jugadorAtacante = game.jugadorAtacante?.toString(),
            estado = game.estado.name,
            turnoActual = game.turnoActual,
            tableroTamano = game.tableroTamano,
            tablero = game.tablero // ← Usar el tablero guardado en la BD
        )
    }
}