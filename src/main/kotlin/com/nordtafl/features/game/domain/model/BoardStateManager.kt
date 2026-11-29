package com.nordtafl.features.game.domain.model

class BoardStateManager(
    private val boardSize: Int = 11
) {

    fun applyMove(
        board: List<String>,
        origen: String,
        destino: String,
        bando: String
    ): List<String> {
        // 1. Convertir el tablero a MutableMap para CaptureEngine
        val boardMap = boardToMap(board)

        // 2. Mover la pieza de origen a destino
        val pieza = boardMap[origen] ?: "VACIO"
        boardMap[origen] = "VACIO"
        boardMap[destino] = pieza

        // 3. Calcular capturas con CaptureEngine
        val captureEngine = CaptureEngine(boardSize)
        captureEngine.calculateCaptures(
            origen = origen,
            destino = destino,
            bandoAtacante = bando.uppercase(),
            board = boardMap
        )

        // 4. Convertir el MutableMap de vuelta a List<String>
        return mapToBoard(boardMap)
    }

    // Convierte List<String> a MutableMap<String, String> (formato "x,y" -> valor)
    private fun boardToMap(board: List<String>): MutableMap<String, String> {
        val map = mutableMapOf<String, String>()
        for (row in 0 until boardSize) {
            for (col in 0 until boardSize) {
                val index = row * boardSize + col
                map["$row,$col"] = board.getOrNull(index) ?: "VACIO"
            }
        }
        return map
    }

    // Convierte MutableMap<String, String> a List<String> (índice = fila * 11 + columna)
    private fun mapToBoard(map: MutableMap<String, String>): List<String> {
        val board = mutableListOf<String>()
        for (row in 0 until boardSize) {
            for (col in 0 until boardSize) {
                board.add(map["$row,$col"] ?: "VACIO")
            }
        }
        return board
    }
}