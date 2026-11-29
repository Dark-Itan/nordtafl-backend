package com.nordtafl.features.game.domain.model

object BoardUtils {

    fun positionToIndex(pos: String, size: Int): Int? {
        return try {
            val (row, col) = pos.split(",").map { it.trim().toInt() }
            if (row in 0 until size && col in 0 until size) row * size + col else null
        } catch (e: Exception) {
            null
        }
    }

    fun indexToPosition(index: Int, size: Int): String? {
        if (index < 0 || index >= size * size) return null
        val row = index / size
        val col = index % size
        return "$row,$col"
    }

    fun parsePosition(pos: String): Pair<Int, Int>? {
        return try {
            val (row, col) = pos.split(",").map { it.trim().toInt() }
            Pair(row, col)
        } catch (e: Exception) {
            null
        }
    }

    fun positionToString(row: Int, col: Int): String = "$row,$col"
}