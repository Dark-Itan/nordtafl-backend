package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface EloJpaRepository : JpaRepository<EloJpaEntity, UUID>