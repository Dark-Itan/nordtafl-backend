package com.nordtafl.features.game.domain.model

class CaptureEngine(private val boardSize: Int) {

    companion object {
        private const val VACIO = "VACIO"
        private const val ATACANTE = "ATACANTE"
        private const val DEFENSOR = "DEFENSOR"
        private const val REY = "REY"
        private const val TRONO_X = 5
        private const val TRONO_Y = 5
    }

    fun calculateCaptures(
        origen: String,
        destino: String,
        bandoAtacante: String,
        board: MutableMap<String, String>
    ): Int {
        val (x, y) = parsePosition(destino)
        val enemigo = if (bandoAtacante == DEFENSOR) ATACANTE else DEFENSOR

        val direcciones = listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)
        return direcciones.sumOf { (dx, dy) ->
            checkCapture(x, y, dx, dy, enemigo, board)
        }
    }

    private fun checkCapture(
        x: Int,
        y: Int,
        dx: Int,
        dy: Int,
        enemigo: String,
        board: MutableMap<String, String>
    ): Int {
        val pos1 = posicion(x + dx, y + dy)
        val pieza = board[pos1] ?: return 0

        if (pieza != enemigo && pieza != REY) return 0

        if (pieza == REY) return capturarRey(pos1, board)

        return capturarPiezaNormal(pos1, posicion(x + 2 * dx, y + 2 * dy), enemigo, board)
    }

    private fun capturarPiezaNormal(
        posPieza: String,
        posDetras: String,
        enemigo: String,
        board: MutableMap<String, String>
    ): Int {
        val aliado = enemigoAliado(enemigo)
        val esAliado = board[posDetras] == aliado
        val esBorde = isBorde(posDetras)
        val esTrono = isTrono(posDetras)

        if (!esAliado && !esBorde && !esTrono) return 0

        board[posPieza] = VACIO
        return 1
    }

    private fun capturarRey(posRey: String, board: MutableMap<String, String>): Int {
        if (!isReyCapturado(posRey, board)) return 0

        board[posRey] = VACIO
        return 1
    }

    private fun isReyCapturado(posRey: String, board: MutableMap<String, String>): Boolean {
        val (x, y) = parsePosition(posRey)
        val atacantes = listOf(
            board[posicion(x + 1, y)],
            board[posicion(x - 1, y)],
            board[posicion(x, y + 1)],
            board[posicion(x, y - 1)]
        ).count { it == ATACANTE }

        return if (isTrono(posRey)) atacantes >= 3 else atacantes == 4
    }

    private fun enemigoAliado(enemigo: String): String {
        return if (enemigo == ATACANTE) DEFENSOR else ATACANTE
    }

    private fun isBorde(pos: String): Boolean {
        val (x, y) = parsePosition(pos)
        return x < 0 || x >= boardSize || y < 0 || y >= boardSize
    }

    private fun isTrono(pos: String): Boolean {
        val (x, y) = parsePosition(pos)
        return x == TRONO_X && y == TRONO_Y
    }

    private fun posicion(x: Int, y: Int) = "$x,$y"

    private fun parsePosition(pos: String): Pair<Int, Int> {
        val parts = pos.split(",")
        return Pair(parts[0].trim().toInt(), parts[1].trim().toInt())
    }
}