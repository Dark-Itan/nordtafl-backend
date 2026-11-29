package com.nordtafl.features.profile.application

import com.nordtafl.features.profile.domain.model.UserStats
import com.nordtafl.features.profile.domain.port.`in`.GetStatsUseCase
import com.nordtafl.features.profile.domain.port.out.StatsRepositoryPort
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetStatsService(
    private val statsRepositoryPort: StatsRepositoryPort
) : GetStatsUseCase {

    override fun execute(userId: UUID): UserStats {
        // Busca en la BD, si no existe, devuelve unos nuevos en 0
        return statsRepositoryPort.findByUserId(userId)
            ?: UserStats(userId = userId)
    }
}