package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "stats", schema = "profile")
class StatsJpaEntity(
    @Id
    @Column(name = "user_id")
    var userId: UUID? = null,

    @Column(name = "partidas_totales", nullable = false)
    var partidasTotales: Int = 0,

    @Column(name = "victorias_defensor", nullable = false)
    var victoriasDefensor: Int = 0,

    @Column(name = "victorias_atacante", nullable = false)
    var victoriasAtacante: Int = 0,

    @Column(name = "derrotas_defensor", nullable = false)
    var derrotasDefensor: Int = 0,

    @Column(name = "derrotas_atacante", nullable = false)
    var derrotasAtacante: Int = 0,

    @Column(name = "movimientos_totales", nullable = false)
    var movimientosTotales: Int = 0,

    @Column(name = "capturas_totales", nullable = false)
    var capturasTotales: Int = 0,

    @Column(name = "tiempo_jugado_seg", nullable = false)
    var tiempoJugadoSeg: Long = 0,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
)