package com.nordtafl.features.game.domain.port.out

import com.nordtafl.features.game.domain.model.Game
import java.util.UUID // <-- Agrega este import

interface GameRepositoryPort {
    fun save(game: Game): Game
    fun findById(id: UUID): Game?
}