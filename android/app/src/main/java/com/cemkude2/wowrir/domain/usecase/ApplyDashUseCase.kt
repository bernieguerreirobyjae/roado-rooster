package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.CascadeStep
import kotlin.random.Random

class ApplyDashUseCase {

    operator fun invoke(
        board: Board,
        preferRow: Boolean,
        colors: Int,
        random: Random,
        step: Int
    ): CascadeStep? {
        var rowBest = 0
        var rowIndex = -1
        for (row in 0 until board.rows) {
            val count = dominant(board, row, true)
            if (count > rowBest) {
                rowBest = count
                rowIndex = row
            }
        }
        var colBest = 0
        var colIndex = -1
        for (col in 0 until board.cols) {
            val count = dominant(board, col, false)
            if (count > colBest) {
                colBest = count
                colIndex = col
            }
        }
        if (rowIndex < 0 && colIndex < 0) return null
        val useRow = when {
            rowIndex < 0 -> false
            colIndex < 0 -> true
            rowBest == colBest -> preferRow
            else -> rowBest > colBest
        }
        val positions = mutableListOf<Int>()
        if (useRow) {
            for (col in 0 until board.cols) {
                val index = board.index(rowIndex, col)
                if (board.cells[index].isTile) positions.add(index)
            }
        } else {
            for (row in 0 until board.rows) {
                val index = board.index(row, colIndex)
                if (board.cells[index].isTile) positions.add(index)
            }
        }
        if (positions.isEmpty()) return null
        val outcome = clearPositions(board, positions, colors, random)
        val nextStep = step + 1
        val points = (outcome.clearedTiles * GameConfig.TILE_POINTS * multiplierFor(nextStep)).toInt()
        return CascadeStep(
            board = outcome.board,
            step = nextStep,
            clearedTiles = outcome.clearedTiles,
            eastWestLanes = if (useRow) 1 else 0,
            northSouthLanes = if (useRow) 0 else 1,
            crossingsBroken = outcome.crossingsBroken,
            mudStripped = outcome.mudStripped,
            points = points
        )
    }

    private fun dominant(board: Board, line: Int, horizontal: Boolean): Int {
        val counts = mutableMapOf<Int, Int>()
        val length = if (horizontal) board.cols else board.rows
        for (step in 0 until length) {
            val cell = if (horizontal) board.at(line, step) else board.at(step, line)
            if (!cell.isTile) continue
            counts[cell.color] = (counts[cell.color] ?: 0) + 1
        }
        return counts.values.maxOrNull() ?: 0
    }
}
