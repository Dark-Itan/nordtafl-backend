package com.nordtafl.features.game.domain.port.`in`

import com.nordtafl.features.game.domain.model.Game
import java.util.UUID

interface CreateGameUseCase {
    fun execute(defensorId: UUID, tableroTamano: Int): Game
}