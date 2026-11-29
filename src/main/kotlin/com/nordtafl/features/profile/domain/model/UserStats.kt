package com.nordtafl.features.profile.domain.model

import java.util.UUID

data class UserStats(
    val userId: UUID,
    val partidasTotales: Int = 0,
    val victoriasDefensor: Int = 0,
    val victoriasAtacante: Int = 0,
    val derrotasDefensor: Int = 0,
    val derrotasAtacante: Int = 0,
    val movimientosTotales: Int = 0,
    val capturasTotales: Int = 0,
    val tiempoJugadoSeg: Long = 0
)