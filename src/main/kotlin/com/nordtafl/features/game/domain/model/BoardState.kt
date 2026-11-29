package com.nordtafl.features.game.domain.model

class BoardState(val size: Int = 11) {
    // Matriz del tablero (0 = Vacio, 1 = Defensor, 2 = Atacante, 3 = Rey)
    private val board = Array(size) { IntArray(size) { 0 } }

    init {
        // Configuración inicial del Hnefatafl 11x11
        board[5][5] = 3 // Rey en el trono
        // Defensores alrededor del rey (simplificado)
        for (i in 3..7) { for (j in 3..7) { if (board[i][j] == 0) board[i][j] = 1 } }
        // Atacantes en los bordes
        for (i in 3..7) { board[0][i] = 2; board[10][i] = 2; board[i][0] = 2; board[i][10] = 2 }
    }

    fun applyMove(origen: String, destino: String) {
        val (oX, oY) = parse(origen)
        val (dX, dY) = parse(destino)
        board[dX][dY] = board[oX][oY]
        board[oX][oY] = 0
    }

    private fun parse(pos: String): Pair<Int, Int> {
        val parts = pos.split(",")
        return Pair(parts[0].trim().toInt(), parts[1].trim().toInt())
    }

    fun toList(): List<String> {
        val list = mutableListOf<String>()
        for (i in 0 until size) {
            for (j in 0 until size) {
                list.add(when (board[i][j]) {
                    1 -> "DEFENSOR"
                    2 -> "ATACANTE"
                    3 -> "REY"
                    else -> "VACIO"
                })
            }
        }
        return list
    }
}