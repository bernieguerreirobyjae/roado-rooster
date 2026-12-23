package com.cemkude2.wowrir.domain.model

data class Board(
    val cols: Int,
    val rows: Int,
    val cells: List<Cell>
) {
    fun index(row: Int, col: Int): Int = row * cols + col
    fun at(row: Int, col: Int): Cell = cells[index(row, col)]
    fun inside(row: Int, col: Int): Boolean = row in 0 until rows && col in 0 until cols
    fun mudCount(): Int = cells.count { it.mud }
    fun crossingCount(): Int = cells.count { it.isCrossing }
}

val ORTHOGONAL: List<Pair<Int, Int>> = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
