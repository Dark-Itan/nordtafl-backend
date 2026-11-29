package com.nordtafl.features.game.domain.model

import java.util.UUID
import kotlin.math.pow
import kotlin.math.roundToInt

enum class ResultadoPartida {
    VICTORIA,
    DERROTA,
    EMPATE
}

data class EloRating(
    val userId: UUID,
    val elo: Int = 1200,
    val partidasJugadas: Int = 0,
    val partidasGanadas: Int = 0,
    val partidasPerdidas: Int = 0,
    val partidasEmpatadas: Int = 0
) {
    fun calcularNuevoElo(eloOponente: Int, resultado: ResultadoPartida): Int {
        val kFactor = 32
        val expectativa = 1.0 / (1.0 + 10.0.pow((eloOponente - elo) / 400.0))
        val puntaje = when (resultado) {
            ResultadoPartida.VICTORIA -> 1.0
            ResultadoPartida.DERROTA -> 0.0
            ResultadoPartida.EMPATE -> 0.5
        }
        return (elo + kFactor * (puntaje - expectativa)).roundToInt()
    }

    fun conResultado(resultado: ResultadoPartida, nuevoElo: Int): EloRating {
        return when (resultado) {
            ResultadoPartida.VICTORIA -> copy(
                elo = nuevoElo,
                partidasJugadas = partidasJugadas + 1,
                partidasGanadas = partidasGanadas + 1
            )
            ResultadoPartida.DERROTA -> copy(
                elo = nuevoElo,
                partidasJugadas = partidasJugadas + 1,
                partidasPerdidas = partidasPerdidas + 1
            )
            ResultadoPartida.EMPATE -> copy(
                elo = nuevoElo,
                partidasJugadas = partidasJugadas + 1,
                partidasEmpatadas = partidasEmpatadas + 1
            )
        }
    }
}