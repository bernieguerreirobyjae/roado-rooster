package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.Cell
import com.cemkude2.wowrir.domain.model.GeneratedBoard
import com.cemkude2.wowrir.domain.model.ORTHOGONAL
import com.cemkude2.wowrir.domain.model.SectionSpec
import kotlin.random.Random

class GenerateBoardUseCase(
    private val findMatches: FindMatchesUseCase,
    private val countSwaps: CountProducingSwapsUseCase
) {

    operator fun invoke(spec: SectionSpec, attempt: Int): GeneratedBoard {
        var tries = 0
        while (tries < GameConfig.MAX_GENERATION_ATTEMPTS) {
            val seed = (spec.index * 7919L) xor ((attempt + tries + 1) * 104729L)
            val board = build(spec, Random(seed))
            if (findMatches(board).isEmpty() && countSwaps(board) >= GameConfig.MIN_PRODUCING_SWAPS) {
                return GeneratedBoard(board, seed)
            }
            tries += 1
        }
        return GeneratedBoard(fallback(spec), spec.index * 7919L)
    }

    fun reshuffle(board: Board, colors: Int, random: Random): Board {
        val cells = board.cells.toMutableList()
        val movable = cells.indices.filter { cells[it].isTile }
        val pool = movable.map { cells[it] }.shuffled(random)
        movable.forEachIndexed { position, index -> cells[index] = pool[position] }
        var candidate = Board(board.cols, board.rows, cells.toList())
        var guard = 0
        while (guard < 12) {
            val runs = findMatches(candidate)
            if (runs.isEmpty()) break
            val repaired = candidate.cells.toMutableList()
            for (run in runs) {
                val target = run.cells[run.cells.size / 2]
                val cell = repaired[target]
                repaired[target] = cell.copy(color = (cell.color + 1) % colors)
            }
            candidate = Board(board.cols, board.rows, repaired)
            guard += 1
        }
        return candidate
    }

    private fun build(spec: SectionSpec, random: Random): Board {
        val cols = GameConfig.BOARD_COLS
        val rows = GameConfig.BOARD_ROWS
        val cells = MutableList(cols * rows) { Cell.empty() }
        placeCrossings(cells, cols, rows, spec, random)
        fillColors(cells, cols, rows, spec.colors, random)
        placeMud(cells, spec.mud, random)
        plantSwaps(cells, cols, rows, spec, random)
        return Board(cols, rows, cells.toList())
    }

    private fun fallback(spec: SectionSpec): Board {
        val cols = GameConfig.BOARD_COLS
        val rows = GameConfig.BOARD_ROWS
        val cells = MutableList(cols * rows) { position ->
            val row = position / cols
            val col = position % cols
            Cell.tile((row + col * 2) % spec.colors)
        }
        val random = Random(spec.index * 31L + 7L)
        placeCrossings(cells, cols, rows, spec, random)
        plantSwaps(cells, cols, rows, spec, random)
        return Board(cols, rows, cells.toList())
    }

    private fun placeCrossings(
        cells: MutableList<Cell>,
        cols: Int,
        rows: Int,
        spec: SectionSpec,
        random: Random
    ) {
        var placed = 0
        var guard = 0
        while (placed < spec.crossings && guard < 240) {
            guard += 1
            val row = 1 + random.nextInt(rows - 2)
            val col = 1 + random.nextInt(cols - 2)
            val index = row * cols + col
            if (cells[index].isCrossing) continue
            var near = false
            for (offset in ORTHOGONAL) {
                val nextRow = row + offset.first
                val nextCol = col + offset.second
                if (nextRow < 0 || nextRow >= rows || nextCol < 0 || nextCol >= cols) continue
                if (cells[nextRow * cols + nextCol].isCrossing) near = true
            }
            if (near) continue
            cells[index] = Cell.crossing(spec.planks)
            placed += 1
        }
    }

    private fun fillColors(
        cells: MutableList<Cell>,
        cols: Int,
        rows: Int,
        colors: Int,
        random: Random
    ) {
        for (row in 0 until rows) {
            for (col in 0 until cols) {
                val index = row * cols + col
                if (cells[index].isCrossing) continue
                val banned = mutableSetOf<Int>()
                if (col >= 3) {
                    val left = colorAt(cells, cols, row, col - 1)
                    if (left >= 0 &&
                        left == colorAt(cells, cols, row, col - 2) &&
                        left == colorAt(cells, cols, row, col - 3)
                    ) {
                        banned.add(left)
                    }
                }
                if (row >= 3) {
                    val up = colorAt(cells, cols, row - 1, col)
                    if (up >= 0 &&
                        up == colorAt(cells, cols, row - 2, col) &&
                        up == colorAt(cells, cols, row - 3, col)
                    ) {
                        banned.add(up)
                    }
                }
                var choice = random.nextInt(colors)
                var guard = 0
                while (banned.contains(choice) && guard < 12) {
                    choice = random.nextInt(colors)
                    guard += 1
                }
                if (banned.contains(choice)) {
                    choice = (0 until colors).first { value -> !banned.contains(value) }
                }
                cells[index] = Cell.tile(choice)
            }
        }
    }

    private fun placeMud(cells: MutableList<Cell>, amount: Int, random: Random) {
        if (amount <= 0) return
        val candidates = cells.indices.filter { cells[it].isTile }.shuffled(random)
        for (index in candidates.take(amount)) {
            cells[index] = cells[index].copy(mud = true)
        }
    }

    private fun plantSwaps(
        cells: MutableList<Cell>,
        cols: Int,
        rows: Int,
        spec: SectionSpec,
        random: Random
    ) {
        var planted = 0
        var guard = 0
        while (planted < GameConfig.MIN_PRODUCING_SWAPS && guard < 160) {
            guard += 1
            val row = random.nextInt(rows - 1)
            val col = random.nextInt(cols - 3)
            val below = row + 1
            val targets = listOf(
                row * cols + col,
                row * cols + col + 1,
                row * cols + col + 2,
                row * cols + col + 3,
                below * cols + col + 2
            )
            if (targets.any { cells[it].isCrossing || cells[it].mud }) continue
            val backup = targets.map { cells[it] }
            val color = random.nextInt(spec.colors)
            val other = (color + 1 + random.nextInt(spec.colors - 1)) % spec.colors
            cells[targets[0]] = Cell.tile(color)
            cells[targets[1]] = Cell.tile(color)
            cells[targets[2]] = Cell.tile(other)
            cells[targets[3]] = Cell.tile(color)
            cells[targets[4]] = Cell.tile(color)
            val probe = Board(cols, rows, cells.toList())
            if (findMatches(probe).isEmpty()) {
                planted += 1
            } else {
                targets.forEachIndexed { position, index -> cells[index] = backup[position] }
            }
        }
    }

    private fun colorAt(cells: List<Cell>, cols: Int, row: Int, col: Int): Int {
        val cell = cells[row * cols + col]
        return if (cell.isTile) cell.color else -1
    }
}
