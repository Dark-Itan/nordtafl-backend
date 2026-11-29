package com.nordtafl.features.profile.domain.port.`in`

import com.nordtafl.features.profile.domain.model.UserPreferences
import java.util.UUID

interface GetPreferencesUseCase {
    fun execute(userId: UUID): UserPreferences
}