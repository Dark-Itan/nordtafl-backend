package com.nordtafl.features.profile.domain.port.out

import com.nordtafl.features.profile.domain.model.UserPreferences
import java.util.UUID

interface ProfileRepositoryPort {
    fun findByUserId(userId: UUID): UserPreferences?
    fun save(preferences: UserPreferences): UserPreferences
}