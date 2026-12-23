package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.MatchRun

class FindMatchesUseCase {

    operator fun invoke(board: Board): List<MatchRun> {
        val runs = mutableListOf<MatchRun>()
        for (row in 0 until board.rows) {
            collect(board, runs, true) { step -> board.index(row, step) }
        }
        for (col in 0 until board.cols) {
            collect(board, runs, false) { step -> board.index(step, col) }
        }
        return runs
    }

    fun touches(board: Board, positions: Collection<Int>): Boolean {
        val runs = invoke(board)
        if (runs.isEmpty()) return false
        val flat = runs.flatMap { it.cells }.toSet()
        return positions.any { flat.contains(it) }
    }

    private inline fun collect(
        board: Board,
        runs: MutableList<MatchRun>,
        horizontal: Boolean,
        indexOf: (Int) -> Int
    ) {
        val length = if (horizontal) board.cols else board.rows
        var start = 0
        while (start < length) {
            val first = board.cells[indexOf(start)]
            if (!first.isTile) {
                start += 1
                continue
            }
            var end = start + 1
            while (end < length) {
                val next = board.cells[indexOf(end)]
                if (!next.isTile || next.color != first.color) break
                end += 1
            }
            if (end - start >= GameConfig.MIN_RUN) {
                runs.add(MatchRun((start until end).map { indexOf(it) }, horizontal))
            }
            start = end
        }
    }
}
