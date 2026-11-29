package com.nordtafl.features.profile.domain.port.`in`

import com.nordtafl.features.profile.domain.model.UserStats
import java.util.UUID

interface GetStatsUseCase {
    fun execute(userId: UUID): UserStats
}