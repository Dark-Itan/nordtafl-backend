package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.EloRating
import com.nordtafl.features.game.domain.port.out.EloRepositoryPort
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class EloPersistenceAdapter(
    private val jpaRepository: EloJpaRepository,
    private val mapper: EloMapper
) : EloRepositoryPort {

    override fun findByUserId(userId: UUID): EloRating? {
        return jpaRepository.findById(userId).map { mapper.toDomain(it) }.orElse(null)
    }

    override fun save(rating: EloRating): EloRating {
        val entity = mapper.toEntity(rating)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }

    override fun saveAll(ratings: List<EloRating>): List<EloRating> {
        val entities = ratings.map { mapper.toEntity(it) }
        val saved = jpaRepository.saveAll(entities)
        return saved.map { mapper.toDomain(it) }
    }

    override fun findTopN(n: Int): List<EloRating> {
        return jpaRepository.findAll()
            .sortedByDescending { it.elo }
            .take(n)
            .map { mapper.toDomain(it) }
    }
}