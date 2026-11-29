package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "elo_ratings", schema = "game")
class EloJpaEntity(
    @Id
    @Column(name = "user_id")
    var userId: UUID,

    @Column(nullable = false)
    var elo: Int = 1200,

    @Column(name = "partidas_jugadas", nullable = false)
    var partidasJugadas: Int = 0,

    @Column(name = "partidas_ganadas", nullable = false)
    var partidasGanadas: Int = 0,

    @Column(name = "partidas_perdidas", nullable = false)
    var partidasPerdidas: Int = 0,

    @Column(name = "partidas_empatadas", nullable = false)
    var partidasEmpatadas: Int = 0,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
)