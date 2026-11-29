package com.nordtafl.features.profile.domain.port.`in`

import com.nordtafl.features.user.domain.model.User
import java.util.UUID

data class GetProfileCommand(
    val userId: UUID
)

interface GetProfileUseCase {

    fun getProfile(command: GetProfileCommand): User
}