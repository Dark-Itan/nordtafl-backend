package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "matchmaking_queue", schema = "game")
class MatchmakingQueueJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "user_id", nullable = false, unique = true)
    var userId: UUID,

    @Column(name = "elo", nullable = false)
    var elo: Int,

    @CreationTimestamp
    @Column(name = "en_cola_desde", nullable = false)
    var enColaDesde: Instant? = null
)