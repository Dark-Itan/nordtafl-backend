package com.nordtafl.features.profile.domain.port.`in`

import java.util.UUID

interface DeleteAccountUseCase {
    fun deleteAccount(userId: UUID, confirmationToken: String)
}