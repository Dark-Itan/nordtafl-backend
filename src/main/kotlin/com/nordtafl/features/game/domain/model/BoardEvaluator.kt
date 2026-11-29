package com.nordtafl.features.game.domain.model

import java.util.UUID

object BoardEvaluator {

    private const val REY = "REY"
    private const val DEFENSOR = "DEFENSOR"
    private const val ATACANTE = "ATACANTE"
    private const val SIZE = 11

    fun evaluate(board: List<String>, bandoBot: String): Int {
        var score = 0
        for (i in board.indices) {
            when (board[i]) {
                REY -> score += evaluateRey(i, bandoBot)
                DEFENSOR -> score += if (bandoBot == "defensor") 10 else -10
                ATACANTE -> score += if (bandoBot == "atacante") 10 else -10
            }
        }
        return score
    }

    fun detectarFinDePartida(
        tablero: List<String>,
        size: Int,
        jugadorDefensor: UUID?,
        jugadorAtacante: UUID?
    ): GameEnd? {
        if (esReyEnEsquina(tablero, size)) return GameEnd(jugadorDefensor, "defensor")
        if (!tablero.contains(REY)) return GameEnd(jugadorAtacante, "atacante")
        return null
    }

    fun esReyEnEsquina(tablero: List<String>, size: Int): Boolean {
        val esquinas = listOf(0, size - 1, size * (size - 1), size * size - 1)
        return esquinas.any { index -> tablero.getOrNull(index) == REY }
    }

    private fun evaluateRey(index: Int, bandoBot: String): Int {
        val row = index / SIZE
        val col = index % SIZE
        if (isEsquina(row, col)) {
            return if (bandoBot == "defensor") 10000 else -10000
        }
        val distanciaEsquina = minOf(
            row + col,
            row + (SIZE - 1 - col),
            (SIZE - 1 - row) + col,
            (SIZE - 1 - row) + (SIZE - 1 - col)
        )
        return if (bandoBot == "defensor") {
            500 - (distanciaEsquina * 10)
        } else {
            -500 + (distanciaEsquina * 10)
        }
    }

    private fun isEsquina(row: Int, col: Int): Boolean {
        return (row == 0 || row == SIZE - 1) && (col == 0 || col == SIZE - 1)
    }
}

data class GameEnd(val ganador: UUID?, val bandoGanador: String)