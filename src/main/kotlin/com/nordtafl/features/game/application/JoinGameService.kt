package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameStatus
import com.nordtafl.features.game.domain.port.`in`.JoinGameUseCase
import com.nordtafl.features.game.domain.port.out.GameRepositoryPort
import com.nordtafl.shared.exception.ConflictException
import com.nordtafl.shared.exception.ResourceNotFoundException
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class JoinGameService(
    private val gameRepositoryPort: GameRepositoryPort
) : JoinGameUseCase {

    override fun execute(gameId: UUID, atacanteId: UUID): Game {
        // 1. Buscamos la partida (Necesitamos agregar findById al repositorio)
        val game = gameRepositoryPort.findById(gameId)
            ?: throw ResourceNotFoundException("GAME_NOT_FOUND", "Partida no encontrada")

        // 2. Validaciones de negocio
        if (game.estado != GameStatus.ESPERANDO) {
            throw ConflictException("GAME_NOT_WAITING", "La partida no está disponible para unirse")
        }
        if (game.jugadorDefensor == atacanteId) {
            throw ConflictException("SAME_PLAYER", "No puedes unirte a tu propia partida")
        }

        // 3. Actualizamos el estado y el jugador
        val updatedGame = game.copy(
            jugadorAtacante = atacanteId,
            estado = GameStatus.EN_CURSO,
            turnoActual = "defensor" // El defensor (creador) empieza
        )

        return gameRepositoryPort.save(updatedGame)
    }
}