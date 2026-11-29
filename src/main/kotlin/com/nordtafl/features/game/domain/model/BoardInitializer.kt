package com.nordtafl.features.game.domain.model

object BoardInitializer {

    fun initialize(size: Int = 11): List<String> {
        require(size == 11) { "El tablero estándar de Hnefatafl debe ser 11x11" }

        val board = MutableList(size * size) { "VACIO" }

        // --- 1. COLOCAR ATACANTES (24) ---
        val atacantes = listOf(
            // Fila superior (0): columnas 3 a 7 (5 piezas)
            3, 4, 5, 6, 7,
            // Fila inferior (10): columnas 3 a 7 (5 piezas)
            (10 * size) + 3, (10 * size) + 4, (10 * size) + 5, (10 * size) + 6, (10 * size) + 7,
            // Columna izquierda (0): filas 3 a 7 (5 piezas)
            (3 * size) + 0, (4 * size) + 0, (5 * size) + 0, (6 * size) + 0, (7 * size) + 0,
            // Columna derecha (10): filas 3 a 7 (5 piezas)
            (3 * size) + 10, (4 * size) + 10, (5 * size) + 10, (6 * size) + 10, (7 * size) + 10,
            // Atacantes en las filas 1 y 9 (columnas 5) (2 piezas)
            (1 * size) + 5, (9 * size) + 5
        )
        atacantes.forEach { board[it] = "ATACANTE" }

        // --- 2. COLOCAR REY (1) ---
        val reyIndex = 5 * size + 5
        board[reyIndex] = "REY"

        // --- 3. COLOCAR DEFENSORES (12) ---
        val defensores = listOf(
            // Fila 4 (arriba): columnas 4, 5, 6
            (4 * size) + 4, (4 * size) + 5, (4 * size) + 6,
            // Fila 5: columnas 3, 4, 6, 7 (el centro es el rey)
            (5 * size) + 3, (5 * size) + 4, (5 * size) + 6, (5 * size) + 7,
            // Fila 6: columnas 4, 5, 6
            (6 * size) + 4, (6 * size) + 5, (6 * size) + 6,
            // Fila 3 y 7: columnas 5 (2 piezas)
            (3 * size) + 5, (7 * size) + 5
        )
        defensores.forEach { board[it] = "DEFENSOR" }

        return board
    }
}