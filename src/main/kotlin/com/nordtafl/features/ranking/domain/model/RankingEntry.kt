package com.nordtafl.features.ranking.domain.model

import java.util.UUID

data class RankingEntry(
    val rank: Int,
    val userId: UUID,
    val nombre: String,
    val elo: Int,
    val avatarUrl: String? = null
)