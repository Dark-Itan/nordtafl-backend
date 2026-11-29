package com.nordtafl.features.ranking.domain.port.`in`

import com.nordtafl.features.ranking.domain.model.RankingEntry

interface GetRankingUseCase {
    fun execute(limit: Int): List<RankingEntry>
}