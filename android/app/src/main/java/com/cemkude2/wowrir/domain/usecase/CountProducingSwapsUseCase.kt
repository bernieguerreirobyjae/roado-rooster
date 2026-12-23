package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.domain.model.Board

class CountProducingSwapsUseCase(private val findMatches: FindMatchesUseCase) {

    operator fun invoke(board: Board): Int {
        var total = 0
        for (row in 0 until board.rows) {
            for (col in 0 until board.cols) {
                if (col + 1 < board.cols && produces(board, row, col, row, col + 1)) total += 1
                if (row + 1 < board.rows && produces(board, row, col, row + 1, col)) total += 1
            }
        }
        return total
    }

    fun produces(board: Board, rowA: Int, colA: Int, rowB: Int, colB: Int): Boolean {
        val first = board.at(rowA, colA)
        val second = board.at(rowB, colB)
        if (!first.isTile || !second.isTile) return false
        if (first.color == second.color) return false
        val from = board.index(rowA, colA)
        val to = board.index(rowB, colB)
        val swapped = swap(board, from, to)
        return findMatches.touches(swapped, listOf(from, to))
    }

    fun swap(board: Board, from: Int, to: Int): Board {
        val cells = board.cells.toMutableList()
        val carried = cells[from]
        cells[from] = cells[to]
        cells[to] = carried
        return board.copy(cells = cells)
    }
}
