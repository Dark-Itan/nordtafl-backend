package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.EloRating
import org.springframework.stereotype.Component

@Component
class EloMapper {
    fun toDomain(entity: EloJpaEntity): EloRating {
        return EloRating(
            userId = entity.userId,
            elo = entity.elo,
            partidasJugadas = entity.partidasJugadas,
            partidasGanadas = entity.partidasGanadas,
            partidasPerdidas = entity.partidasPerdidas,
            partidasEmpatadas = entity.partidasEmpatadas
        )
    }

    fun toEntity(domain: EloRating): EloJpaEntity {
        return EloJpaEntity(
            userId = domain.userId,
            elo = domain.elo,
            partidasJugadas = domain.partidasJugadas,
            partidasGanadas = domain.partidasGanadas,
            partidasPerdidas = domain.partidasPerdidas,
            partidasEmpatadas = domain.partidasEmpatadas
        )
    }
}