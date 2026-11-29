package com.nordtafl.features.game.domain.port.out

import com.nordtafl.features.game.domain.model.EloRating
import java.util.UUID

interface EloRepositoryPort {
    fun findByUserId(userId: UUID): EloRating?
    fun save(rating: EloRating): EloRating
    fun saveAll(ratings: List<EloRating>): List<EloRating>
    fun findTopN(n: Int): List<EloRating>
}