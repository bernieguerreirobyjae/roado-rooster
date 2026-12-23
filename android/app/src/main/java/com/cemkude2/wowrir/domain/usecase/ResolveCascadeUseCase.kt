package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.CascadeStep
import com.cemkude2.wowrir.domain.model.Cell
import com.cemkude2.wowrir.domain.model.ORTHOGONAL
import kotlin.math.min
import kotlin.random.Random

internal data class ClearOutcome(
    val board: Board,
    val clearedTiles: Int,
    val mudStripped: Int,
    val crossingsBroken: Int
)

internal fun multiplierFor(step: Int): Float =
    min(1f + 0.5f * (step - 1), GameConfig.MAX_MULTIPLIER)

internal fun clearPositions(
    board: Board,
    positions: Collection<Int>,
    colors: Int,
    random: Random
): ClearOutcome {
    val cells = board.cells.toMutableList()
    var cleared = 0
    var mudStripped = 0
    val touched = mutableListOf<Int>()
    for (position in positions) {
        val cell = cells[position]
        if (!cell.isTile) continue
        if (cell.mud) {
            cells[position] = cell.copy(mud = false)
            mudStripped += 1
        } else {
            cells[position] = Cell.empty()
            cleared += 1
        }
        touched.add(position)
    }
    var broken = 0
    val damaged = mutableSetOf<Int>()
    for (position in touched) {
        val row = position / board.cols
        val col = position % board.cols
        for (offset in ORTHOGONAL) {
            val nextRow = row + offset.first
            val nextCol = col + offset.second
            if (!board.inside(nextRow, nextCol)) continue
            val index = board.index(nextRow, nextCol)
            if (!cells[index].isCrossing || damaged.contains(index)) continue
            damaged.add(index)
            val planks = cells[index].planks - 1
            if (planks <= 0) {
                cells[index] = Cell.empty()
                broken += 1
            } else {
                cells[index] = cells[index].copy(planks = planks)
            }
        }
    }
    val settled = refill(Board(board.cols, board.rows, cells), colors, random)
    return ClearOutcome(settled, cleared, mudStripped, broken)
}

internal fun refill(board: Board, colors: Int, random: Random): Board {
    val cells = board.cells.toMutableList()
    for (col in 0 until board.cols) {
        var bottom = board.rows - 1
        while (bottom >= 0) {
            if (cells[board.index(bottom, col)].isCrossing) {
                bottom -= 1
                continue
            }
            var top = bottom
            while (top - 1 >= 0 && !cells[board.index(top - 1, col)].isCrossing) {
                top -= 1
            }
            compact(cells, board, col, top, bottom, colors, random)
            bottom = top - 1
        }
    }
    return Board(board.cols, board.rows, cells)
}

private fun compact(
    cells: MutableList<Cell>,
    board: Board,
    col: Int,
    top: Int,
    bottom: Int,
    colors: Int,
    random: Random
) {
    val kept = mutableListOf<Cell>()
    for (row in bottom downTo top) {
        val cell = cells[board.index(row, col)]
        if (!cell.isEmptyCell) kept.add(cell)
    }
    var write = bottom
    for (cell in kept) {
        cells[board.index(write, col)] = cell
        write -= 1
    }
    while (write >= top) {
        cells[board.index(write, col)] = Cell.tile(biasedColor(cells, board, write, col, colors, random))
        write -= 1
    }
}

private fun biasedColor(
    cells: List<Cell>,
    board: Board,
    row: Int,
    col: Int,
    colors: Int,
    random: Random
): Int {
    if (random.nextInt(100) < 55) {
        var probe = row + 1
        val limit = min(row + 2, board.rows - 1)
        while (probe <= limit) {
            val cell = cells[board.index(probe, col)]
            if (cell.isTile) return cell.color
            probe += 1
        }
    }
    return random.nextInt(colors)
}

class ResolveCascadeUseCase(private val findMatches: FindMatchesUseCase) {

    operator fun invoke(
        board: Board,
        colors: Int,
        random: Random,
        startStep: Int
    ): List<CascadeStep> {
        val steps = mutableListOf<CascadeStep>()
        var current = board
        var step = startStep
        while (steps.size < 12) {
            val runs = findMatches(current)
            if (runs.isEmpty()) break
            var eastWest = 0
            var northSouth = 0
            val positions = linkedSetOf<Int>()
            for (run in runs) {
                val lanes = if (run.cells.size >= 6) 2 else 1
                if (run.horizontal) eastWest += lanes else northSouth += lanes
                positions.addAll(run.cells)
            }
            val outcome = clearPositions(current, positions, colors, random)
            step += 1
            val points = (outcome.clearedTiles * GameConfig.TILE_POINTS * multiplierFor(step)).toInt()
            steps.add(
                CascadeStep(
                    board = outcome.board,
                    step = step,
                    clearedTiles = outcome.clearedTiles,
                    eastWestLanes = eastWest,
                    northSouthLanes = northSouth,
                    crossingsBroken = outcome.crossingsBroken,
                    mudStripped = outcome.mudStripped,
                    points = points
                )
            )
            current = outcome.board
        }
        return steps
    }
}
