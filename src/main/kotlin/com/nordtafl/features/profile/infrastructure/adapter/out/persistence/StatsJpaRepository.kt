package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface StatsJpaRepository : JpaRepository<StatsJpaEntity, UUID>