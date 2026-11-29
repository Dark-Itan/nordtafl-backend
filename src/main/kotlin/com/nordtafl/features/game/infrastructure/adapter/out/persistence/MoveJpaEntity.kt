package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "moves", schema = "game")
class MoveJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    var id: UUID? = null,

    @Column(name = "game_id", nullable = false)
    var gameId: UUID,

    @Column(name = "numero_movimiento", nullable = false)
    var numeroMovimiento: Int,

    @Column(name = "jugador", nullable = false)
    var jugador: UUID,

    @Column(name = "bando", nullable = false, length = 20)
    var bando: String,

    @Column(name = "posicion_origen", nullable = false, length = 5)
    var posicionOrigen: String,

    @Column(name = "posicion_destino", nullable = false, length = 5)
    var posicionDestino: String,

    @Column(name = "fue_captura", nullable = false)
    var fueCaptura: Boolean = false,

    @Column(name = "fichas_capturadas", nullable = false)
    var fichasCapturadas: Int = 0,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null
)