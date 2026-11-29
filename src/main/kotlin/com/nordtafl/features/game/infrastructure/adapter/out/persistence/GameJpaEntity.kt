package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "games", schema = "game")
class GameJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID? = null,

    @Column(name = "jugador_defensor", nullable = false)
    var jugadorDefensor: UUID,

    @Column(name = "jugador_atacante")
    var jugadorAtacante: UUID? = null,

    @Column(name = "estado", nullable = false, length = 20)
    var estado: String = "esperando",

    @Column(name = "turno_actual", nullable = false, length = 20)
    var turnoActual: String = "defensor",

    @Column(name = "movimientos_total", nullable = false)
    var movimientosTotal: Int = 0,

    @Column(name = "ganador")
    var ganador: UUID? = null,

    @Column(name = "bando_ganador", length = 20)
    var bandoGanador: String? = null,

    @Column(name = "tablero_tamano", nullable = false)
    var tableroTamano: Int = 11,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null,

    @Column(name = "tablero", columnDefinition = "TEXT")
    var tablero: String? = null,
)