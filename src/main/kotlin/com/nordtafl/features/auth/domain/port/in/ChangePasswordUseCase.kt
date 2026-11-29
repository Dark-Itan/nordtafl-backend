package com.nordtafl.features.auth.domain.port.`in`

import java.util.UUID

data class ChangePasswordCommand(
    val userId: UUID,
    val currentPassword: String,
    val newPassword: String
)

interface ChangePasswordUseCase {
    fun execute(command: ChangePasswordCommand)
}