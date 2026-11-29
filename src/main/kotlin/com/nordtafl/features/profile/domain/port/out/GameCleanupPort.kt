package com.nordtafl.features.profile.domain.port.out

import java.util.UUID

interface GameCleanupPort {
    fun deleteAllByUserId(userId: UUID)
}