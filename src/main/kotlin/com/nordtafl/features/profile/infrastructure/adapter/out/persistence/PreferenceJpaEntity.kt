package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import com.nordtafl.features.user.infrastructure.adapter.out.persistence.UserJpaEntity
import jakarta.persistence.*
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "preferences", schema = "profile")
class PreferenceJpaEntity(

    @Id
    @Column(name = "user_id")
    var userId: UUID? = null,

    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    var user: UserJpaEntity? = null,

    @Column(nullable = false, length = 20)
    var tema: String = "oscuro",

    @Column(nullable = false, length = 10)
    var idioma: String = "es",

    @Column(name = "notificaciones_push", nullable = false)
    var notificacionesPush: Boolean = true,

    @Column(name = "notificaciones_email", nullable = false)
    var notificacionesEmail: Boolean = true,

    @Column(name = "mostrar_elo", nullable = false)
    var mostrarElo: Boolean = true,

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant? = null,

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant? = null
)