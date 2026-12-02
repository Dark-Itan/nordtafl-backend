package com.nordtafl.features.game.domain.model

import java.time.Instant
import java.util.UUID

data class GameHistoryEntry(
    val id: UUID,
    val oponenteId: UUID?,
    val resultado: String,
    val fecha: Instant,
    val eloCambio: Int?
)
