package com.nordtafl.features.profile.domain.port.out

import com.nordtafl.features.profile.domain.model.UserStats
import java.util.UUID

interface StatsRepositoryPort {
    fun findByUserId(userId: UUID): UserStats?
    fun save(stats: UserStats): UserStats
}