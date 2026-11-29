package com.nordtafl.features.profile.application

import com.nordtafl.features.profile.domain.model.UserPreferences
import com.nordtafl.features.profile.domain.port.`in`.GetPreferencesUseCase
import com.nordtafl.features.profile.domain.port.out.ProfileRepositoryPort
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class GetPreferencesService(
    private val repositoryPort: ProfileRepositoryPort
) : GetPreferencesUseCase {
    override fun execute(userId: UUID): UserPreferences {
        return repositoryPort.findByUserId(userId)
            ?: UserPreferences(userId = userId)
    }
}