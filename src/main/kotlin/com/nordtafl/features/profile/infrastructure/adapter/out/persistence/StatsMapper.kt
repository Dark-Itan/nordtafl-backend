package com.nordtafl.features.profile.infrastructure.adapter.out.persistence

import com.nordtafl.features.profile.domain.model.UserStats
import org.springframework.stereotype.Component

@Component
class StatsMapper {
    fun toDomain(entity: StatsJpaEntity): UserStats {
        return UserStats(
            userId = entity.userId!!,
            partidasTotales = entity.partidasTotales,
            victoriasDefensor = entity.victoriasDefensor,
            victoriasAtacante = entity.victoriasAtacante,
            derrotasDefensor = entity.derrotasDefensor,
            derrotasAtacante = entity.derrotasAtacante,
            movimientosTotales = entity.movimientosTotales,
            capturasTotales = entity.capturasTotales,
            tiempoJugadoSeg = entity.tiempoJugadoSeg
        )
    }

    fun toEntity(domain: UserStats): StatsJpaEntity {
        return StatsJpaEntity(
            userId = domain.userId,
            partidasTotales = domain.partidasTotales,
            victoriasDefensor = domain.victoriasDefensor,
            victoriasAtacante = domain.victoriasAtacante,
            derrotasDefensor = domain.derrotasDefensor,
            derrotasAtacante = domain.derrotasAtacante,
            movimientosTotales = domain.movimientosTotales,
            capturasTotales = domain.capturasTotales,
            tiempoJugadoSeg = domain.tiempoJugadoSeg
        )
    }
}