package com.nordtafl.features.ranking.application

import com.nordtafl.features.game.domain.port.out.EloRepositoryPort
import com.nordtafl.features.game.domain.port.out.SystemOpponentPort
import com.nordtafl.features.ranking.domain.model.RankingEntry
import com.nordtafl.features.ranking.domain.port.`in`.GetRankingUseCase
import com.nordtafl.features.user.domain.port.out.UserRepositoryPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GetRankingService(
    private val eloRepositoryPort: EloRepositoryPort,
    private val userRepositoryPort: UserRepositoryPort,
    private val systemOpponentPort: SystemOpponentPort
) : GetRankingUseCase {

    @Transactional(readOnly = true)
    override fun execute(limit: Int): List<RankingEntry> {
        val botId = systemOpponentPort.getSystemOpponentId()

        return eloRepositoryPort.findTopN(limit)
            .mapIndexed { index, elo ->
                val user = userRepositoryPort.findById(elo.userId)

                val nombre = if (elo.userId == botId) {
                    "Sistema (Bot)"
                } else {
                    user?.nombre ?: "Jugador Desconocido"
                }

                val avatarUrl = if (elo.userId == botId) null else user?.avatarUrl

                RankingEntry(
                    rank = index + 1,
                    userId = elo.userId,
                    nombre = nombre,
                    elo = elo.elo,
                    avatarUrl = avatarUrl
                )
            }
    }
}