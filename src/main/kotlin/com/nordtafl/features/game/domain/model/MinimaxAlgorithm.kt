package com.nordtafl.features.game.domain.model

class MinimaxAlgorithm(
    private val evaluator: BoardEvaluator,
    private val maxDepth: Int = 3
) {

    fun findBestMove(
        board: List<String>,
        bando: String,
        size: Int = 11
    ): Pair<String, String>? {
        var mejorMovimiento: Pair<String, String>? = null
        var mejorPuntuacion = Int.MIN_VALUE

        val movimientos = generarMovimientos(board, bando, size)

        for ((origen, destino) in movimientos) {
            val tableroSimulado = simularMovimiento(board, origen, destino, size, bando)

            // 1. Si el movimiento captura al rey, es victoria inmediata
            if (bando == "atacante" && !tableroSimulado.contains("REY")) {
                return Pair(origen, destino)
            }

            // 2. Bonificación por captura inmediata (elimina piezas enemigas)
            val enemigo = if (bando == "atacante") "DEFENSOR" else "ATACANTE"
            val capturas = board.count { it == enemigo } - tableroSimulado.count { it == enemigo }

            val puntuacionBase = minimax(tableroSimulado, maxDepth - 1, false, bando, size, Int.MIN_VALUE, Int.MAX_VALUE)
            val puntuacion = puntuacionBase + (capturas * 100)

            if (puntuacion > mejorPuntuacion) {
                mejorPuntuacion = puntuacion
                mejorMovimiento = Pair(origen, destino)
            }
        }

        return mejorMovimiento
    }

    private fun minimax(
        board: List<String>,
        depth: Int,
        esMaximizador: Boolean,
        bandoBot: String,
        size: Int,
        alpha: Int,
        beta: Int
    ): Int {
        if (depth == 0) return evaluator.evaluate(board, bandoBot)

        val bandoActual = if (esMaximizador) bandoBot else if (bandoBot == "atacante") "defensor" else "atacante"
        val movimientos = generarMovimientos(board, bandoActual, size)

        if (movimientos.isEmpty()) return evaluator.evaluate(board, bandoBot)

        var alphaLocal = alpha
        var betaLocal = beta

        if (esMaximizador) {
            var maxEval = Int.MIN_VALUE
            for ((origen, destino) in movimientos) {
                val tableroSimulado = simularMovimiento(board, origen, destino, size, bandoActual)
                val eval = minimax(tableroSimulado, depth - 1, false, bandoBot, size, alphaLocal, betaLocal)
                maxEval = maxOf(maxEval, eval)
                alphaLocal = maxOf(alphaLocal, eval)
                if (betaLocal <= alphaLocal) break
            }
            return maxEval
        } else {
            var minEval = Int.MAX_VALUE
            for ((origen, destino) in movimientos) {
                val tableroSimulado = simularMovimiento(board, origen, destino, size, bandoActual)
                val eval = minimax(tableroSimulado, depth - 1, true, bandoBot, size, alphaLocal, betaLocal)
                minEval = minOf(minEval, eval)
                betaLocal = minOf(betaLocal, eval)
                if (betaLocal <= alphaLocal) break
            }
            return minEval
        }
    }

    private fun generarMovimientos(board: List<String>, bando: String, size: Int): List<Pair<String, String>> {
        val pieza = if (bando == "atacante") "ATACANTE" else "DEFENSOR"
        val movimientos = mutableListOf<Pair<String, String>>()

        for (i in board.indices) {
            if (board[i] != pieza && !(bando == "defensor" && board[i] == "REY")) continue

            val origen = BoardUtils.indexToPosition(i, size) ?: continue
            val (origenRow, origenCol) = BoardUtils.parsePosition(origen) ?: continue

            for ((dRow, dCol) in listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)) {
                var r = origenRow + dRow
                var c = origenCol + dCol
                while (r in 0 until size && c in 0 until size) {
                    val idx = r * size + c
                    if (board[idx] == "VACIO") {
                        movimientos.add(Pair(origen, BoardUtils.positionToString(r, c)))
                    } else break
                    r += dRow
                    c += dCol
                }
            }
        }
        return movimientos
    }

    // SIMULA EL MOVIMIENTO Y LAS CAPTURAS
    private fun simularMovimiento(
        board: List<String>,
        origen: String,
        destino: String,
        size: Int,
        bando: String
    ): List<String> {
        // 1. Convertir el tablero a MutableMap para CaptureEngine
        val boardMap = boardToMap(board, size)

        // 2. Mover la pieza de origen a destino
        val pieza = boardMap[origen] ?: "VACIO"
        boardMap[origen] = "VACIO"
        boardMap[destino] = pieza

        // 3. Calcular capturas con CaptureEngine
        val captureEngine = CaptureEngine(size)
        captureEngine.calculateCaptures(
            origen = origen,
            destino = destino,
            bandoAtacante = bando.uppercase(),
            board = boardMap
        )

        // 4. Convertir el MutableMap de vuelta a List<String>
        return mapToBoard(boardMap, size)
    }

    private fun boardToMap(board: List<String>, size: Int): MutableMap<String, String> {
        val map = mutableMapOf<String, String>()
        for (row in 0 until size) {
            for (col in 0 until size) {
                val index = row * size + col
                map["$row,$col"] = board.getOrNull(index) ?: "VACIO"
            }
        }
        return map
    }

    private fun mapToBoard(map: MutableMap<String, String>, size: Int): List<String> {
        val board = mutableListOf<String>()
        for (row in 0 until size) {
            for (col in 0 until size) {
                board.add(map["$row,$col"] ?: "VACIO")
            }
        }
        return board
    }
}