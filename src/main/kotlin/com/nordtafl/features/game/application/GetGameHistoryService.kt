package com.nordtafl.features.game.application

import com.nordtafl.features.game.domain.port.`in`.GameHistoryResult
import com.nordtafl.features.game.domain.port.`in`.GetGameHistoryUseCase
import com.nordtafl.features.game.domain.port.out.GameHistoryRepositoryPort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class GetGameHistoryService(
    private val gameHistoryRepositoryPort: GameHistoryRepositoryPort,
    private val userRepositoryPort: UserRepositoryPort,
    private val systemOpponentPort: SystemOpponentPort
) : GetGameHistoryUseCase {

    @Transactional(readOnly = true)
    override fun execute(userId: UUID, limit: Int): List<GameHistoryResult> {
        val botId = systemOpponentPort.getSystemOpponentId()
        val safeLimit = limit.coerceIn(1, 50)

        return gameHistoryRepositoryPort.findHistoryByUserId(userId, safeLimit)
            .map { entry ->
                val oponenteId = entry.oponenteId
                val oponenteNombre = when {
                    oponenteId == null -> "Jugador Desconocido"
                    oponenteId == botId -> "Sistema (Bot)"
                    else -> userRepositoryPort.findById(oponenteId)?.nombre ?: "Jugador Desconocido"
                }

                GameHistoryResult(
                    id = entry.id,
                    oponenteNombre = oponenteNombre,
                    resultado = entry.resultado,
                    fecha = entry.fecha,
                    eloCambio = entry.eloCambio
                )
            }
    }
}
