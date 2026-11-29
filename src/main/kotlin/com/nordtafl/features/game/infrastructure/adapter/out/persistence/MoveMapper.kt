package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.nordtafl.features.game.domain.model.Move
import org.springframework.stereotype.Component

@Component
class MoveMapper {
    fun toDomain(entity: MoveJpaEntity): Move {
        return Move(
            id = entity.id,
            gameId = entity.gameId,
            numeroMovimiento = entity.numeroMovimiento,
            jugador = entity.jugador,
            bando = entity.bando,
            posicionOrigen = entity.posicionOrigen,
            posicionDestino = entity.posicionDestino,
            fueCaptura = entity.fueCaptura,
            fichasCapturadas = entity.fichasCapturadas
        )
    }

    fun toEntity(domain: Move): MoveJpaEntity {
        return MoveJpaEntity(
            id = domain.id,
            gameId = domain.gameId,
            numeroMovimiento = domain.numeroMovimiento,
            jugador = domain.jugador,
            bando = domain.bando,
            posicionOrigen = domain.posicionOrigen,
            posicionDestino = domain.posicionDestino,
            fueCaptura = domain.fueCaptura,
            fichasCapturadas = domain.fichasCapturadas
        )
    }
}