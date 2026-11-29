package com.nordtafl.features.game.infrastructure.adapter.out.persistence

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import com.nordtafl.features.game.domain.model.Game
import com.nordtafl.features.game.domain.model.GameStatus
import org.springframework.stereotype.Component

@Component
class GameMapper(
    private val objectMapper: ObjectMapper
) {
    fun toDomain(entity: GameJpaEntity): Game {
        return Game(
            id = entity.id,
            jugadorDefensor = entity.jugadorDefensor,
            jugadorAtacante = entity.jugadorAtacante,
            estado = GameStatus.valueOf(entity.estado.uppercase()),
            tableroTamano = entity.tableroTamano,
            turnoActual = entity.turnoActual,
            movimientosTotal = entity.movimientosTotal,
            ganador = entity.ganador,
            bandoGanador = entity.bandoGanador,
            tablero = entity.tablero?.let {
                objectMapper.readValue(it, object : TypeReference<List<String>>() {})
            } ?: emptyList()
        )
    }

    fun toEntity(domain: Game): GameJpaEntity {
        return GameJpaEntity(
            id = domain.id,
            jugadorDefensor = domain.jugadorDefensor,
            jugadorAtacante = domain.jugadorAtacante,
            estado = domain.estado.name.lowercase(),
            tableroTamano = domain.tableroTamano,
            turnoActual = domain.turnoActual,
            movimientosTotal = domain.movimientosTotal,
            ganador = domain.ganador,
            bandoGanador = domain.bandoGanador,
            tablero = objectMapper.writeValueAsString(domain.tablero)
        )
    }
}