package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import com.nordtafl.features.profile.domain.model.UserStats
import com.nordtafl.features.profile.domain.port.out.StatsRepositoryPort
import org.springframework.stereotype.Component
import java.util.UUID

@Component
class StatsPersistenceAdapter(
    private val jpaRepository: StatsJpaRepository,
    private val mapper: StatsMapper
) : StatsRepositoryPort {

    override fun findByUserId(userId: UUID): UserStats? {
        return jpaRepository.findById(userId).map { mapper.toDomain(it) }.orElse(null)
    }

    override fun save(stats: UserStats): UserStats {
        val entity = mapper.toEntity(stats)
        val saved = jpaRepository.save(entity)
        return mapper.toDomain(saved)
    }
}