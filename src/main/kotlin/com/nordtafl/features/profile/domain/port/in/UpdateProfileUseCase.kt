package com.nordtafl.features.profile.domain.port.`in`

import com.nordtafl.features.user.domain.model.User
import java.util.UUID

data class UpdateProfileCommand(
    val userId: UUID,
    val nuevoNombre: String
)

interface UpdateProfileUseCase {
    fun execute(command: UpdateProfileCommand): User
}