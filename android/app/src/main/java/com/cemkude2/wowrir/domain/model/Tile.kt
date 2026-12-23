package com.cemkude2.wowrir.domain.model

data class Cell(
    val color: Int,
    val planks: Int,
    val mud: Boolean
) {
    val isCrossing: Boolean get() = planks > 0
    val isEmptyCell: Boolean get() = planks == 0 && color < 0
    val isTile: Boolean get() = planks == 0 && color >= 0

    companion object {
        const val NONE = -1
        fun empty(): Cell = Cell(NONE, 0, false)
        fun crossing(planks: Int): Cell = Cell(NONE, planks, false)
        fun tile(color: Int, mud: Boolean = false): Cell = Cell(color, 0, mud)
    }
}
