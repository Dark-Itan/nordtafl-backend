package com.nordtafl.features.game.domain.model

import com.nordtafl.shared.exception.ValidationException

class BoardValidator(private val boardSize: Int) {

    fun validateMove(origen: String, destino: String) {
        val (origenX, origenY) = parsePosition(origen)
        val (destinoX, destinoY) = parsePosition(destino)

        // 1. Validar que las coordenadas estén dentro del tablero
        if (!isWithinBounds(origenX, origenY) || !isWithinBounds(destinoX, destinoY)) {
            throw ValidationException("La posicion esta fuera del tablero (0 a ${boardSize - 1})", "OUT_OF_BOUNDS")
        }

        // 2. Validar que se mueva (no puede quedarse en el mismo lugar)
        if (origenX == destinoX && origenY == destinoY) {
            throw ValidationException("Debes mover la ficha a una casilla diferente", "INVALID_MOVE")
        }

        // 3. Validar que sea en línea recta (misma fila o misma columna)
        val esMismaFila = origenY == destinoY
        val esMismaColumna = origenX == destinoX

        if (!esMismaFila && !esMismaColumna) {
            throw ValidationException("Las fichas solo se mueven en linea recta (horizontal o vertical)", "DIAGONAL_MOVE_NOT_ALLOWED")
        }

    }

    private fun parsePosition(pos: String): Pair<Int, Int> {
        try {
            val parts = pos.split(",")
            return Pair(parts[0].trim().toInt(), parts[1].trim().toInt())
        } catch (e: Exception) {
            throw ValidationException("Formato de posicion invalido. Usa 'x,y' (ej. '1,1')", "INVALID_POSITION_FORMAT")
        }
    }

    private fun isWithinBounds(x: Int, y: Int): Boolean {
        return x in 0 until boardSize && y in 0 until boardSize
    }
}