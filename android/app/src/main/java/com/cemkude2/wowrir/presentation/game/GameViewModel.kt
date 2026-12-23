package com.cemkude2.wowrir.presentation.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.core.di.TrailEngine
import com.cemkude2.wowrir.data.sample.SampleData
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.CascadeStep
import com.cemkude2.wowrir.domain.model.RoundOutcome
import com.cemkude2.wowrir.domain.model.SectionSpec
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.min
import kotlin.random.Random

class GameViewModel(
    private val progress: ProgressRepository,
    private val engine: TrailEngine
) : ViewModel() {

    private val _state = MutableStateFlow(GameUiState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private val summaries = Channel<RoundSummary>(Channel.BUFFERED)
    val results: Flow<RoundSummary> = summaries.receiveAsFlow()

    private var spec: SectionSpec = SampleData.sectionAt(0)
    private var random: Random = Random(1)
    private var backstop: Job? = null
    private var sequence: Job? = null
    private var bannerJob: Job? = null
    private var attemptKey = -1
    private var salt = 0
    private var ended = false

    fun startSection(sectionIndex: Int, attempt: Int) {
        if (attemptKey == attempt) return
        attemptKey = attempt
        salt = 0
        beginRound(sectionIndex, attempt)
    }

    fun restart() {
        salt += 1
        beginRound(spec.index, attemptKey * 31 + salt)
    }

    fun onTileTap(index: Int) {
        val current = _state.value
        if (current.busy || current.paused || ended) return
        if (index !in current.board.cells.indices) return
        if (!current.board.cells[index].isTile) return
        val selected = current.selected
        when {
            selected < 0 -> _state.update { it.copy(selected = index) }
            selected == index -> _state.update { it.copy(selected = -1) }
            adjacent(current.board, selected, index) -> performSwap(selected, index)
            else -> _state.update { it.copy(selected = index) }
        }
    }

    fun onDash() {
        val current = _state.value
        if (current.busy || current.paused || ended) return
        if (current.dashCharges < GameConfig.DASH_CHARGES) return
        sequence?.cancel()
        sequence = viewModelScope.launch {
            _state.update {
                it.copy(
                    busy = true,
                    selected = -1,
                    dashCharges = 0,
                    moves = (it.moves - 1).coerceAtLeast(0)
                )
            }
            val preferRow = current.eastWest < current.eastWestTarget
            val step = engine.applyDash(current.board, preferRow, spec.colors, random, 0)
            if (step == null) {
                _state.update { it.copy(busy = false) }
                return@launch
            }
            delay(GameConfig.CASCADE_STEP_MS)
            applyStep(step)
            runCascade(step.board, step.crossingsBroken)
        }
    }

    fun pause() {
        if (ended) {
            backstop?.cancel()
            return
        }
        backstop?.cancel()
        _state.update { it.copy(paused = true) }
    }

    fun resume() {
        if (ended) return
        _state.update { it.copy(paused = false) }
        armBackstop()
    }

    fun openRules() {
        backstop?.cancel()
        _state.update { it.copy(rulesVisible = true) }
    }

    fun closeRules() {
        _state.update { it.copy(rulesVisible = false) }
        armBackstop()
    }

    override fun onCleared() {
        backstop?.cancel()
        sequence?.cancel()
        bannerJob?.cancel()
        super.onCleared()
    }

    private fun beginRound(sectionIndex: Int, attempt: Int) {
        sequence?.cancel()
        backstop?.cancel()
        bannerJob?.cancel()
        ended = false
        spec = SampleData.sectionAt(sectionIndex)
        val generated = engine.generateBoard(spec, attempt)
        random = Random(generated.seed)
        _state.value = GameUiState(
            board = generated.board,
            sectionIndex = spec.index,
            sectionNameRes = spec.nameRes,
            sectionCount = SampleData.sections.size,
            moves = spec.moves,
            eastWestTarget = spec.eastWest,
            northSouthTarget = spec.northSouth,
            crossingsTarget = spec.crossings,
            mudLeft = generated.board.mudCount(),
            symbols = progress.symbolsEnabled()
        )
        armBackstop()
    }

    private fun performSwap(from: Int, to: Int) {
        val current = _state.value
        val swapped = engine.countSwaps.swap(current.board, from, to)
        val valid = engine.findMatches(swapped).isNotEmpty()
        sequence?.cancel()
        sequence = viewModelScope.launch {
            _state.update { it.copy(busy = true, selected = -1, board = swapped) }
            delay(GameConfig.SWAP_ANIM_MS)
            if (!valid) {
                _state.update { it.copy(board = current.board) }
                delay(GameConfig.INVALID_ANIM_MS)
                val streak = current.stumbleStreak + 1
                _state.update {
                    it.copy(
                        moves = (it.moves - 1).coerceAtLeast(0),
                        stumbleStreak = streak,
                        busy = false
                    )
                }
                if (streak >= GameConfig.STUMBLE_LIMIT) {
                    endRound(RoundOutcome.STUMBLED)
                    return@launch
                }
                armBackstop()
                if (_state.value.moves <= 0) endRound(RoundOutcome.OUT_OF_MOVES)
                return@launch
            }
            _state.update {
                it.copy(moves = (it.moves - 1).coerceAtLeast(0), stumbleStreak = 0)
            }
            runCascade(swapped, 0)
        }
    }

    private suspend fun runCascade(startBoard: Board, carriedCrossings: Int) {
        val steps = engine.resolveCascade(startBoard, spec.colors, random, 0)
        var brokenInChain = carriedCrossings
        for (step in steps) {
            delay(GameConfig.CASCADE_STEP_MS)
            brokenInChain += step.crossingsBroken
            applyStep(step)
        }
        if (brokenInChain >= 2) {
            _state.update { it.copy(moves = it.moves + GameConfig.FEED_BONUS_MOVES) }
            showBanner(Banner.FEED_BONUS)
        }
        _state.update { it.copy(busy = false, chainStep = 0) }
        if (goalsMet()) {
            endRound(RoundOutcome.SECTION_OPENED)
            return
        }
        ensurePlayable()
        armBackstop()
        if (_state.value.moves <= 0) endRound(RoundOutcome.OUT_OF_MOVES)
    }

    private fun applyStep(step: CascadeStep) {
        _state.update { current ->
            val laneScore = (step.eastWestLanes + step.northSouthLanes) * GameConfig.LANE_BONUS
            val crossScore = step.crossingsBroken * GameConfig.CROSSING_BONUS
            current.copy(
                board = step.board,
                score = current.score + step.points + laneScore + crossScore,
                eastWest = current.eastWest + step.eastWestLanes,
                northSouth = current.northSouth + step.northSouthLanes,
                lanes = current.lanes + step.eastWestLanes + step.northSouthLanes,
                crossingsBroken = current.crossingsBroken + step.crossingsBroken,
                chainStep = step.step,
                bestChain = maxOf(current.bestChain, step.step),
                dashCharges = if (step.step > 1) {
                    min(current.dashCharges + 1, GameConfig.DASH_CHARGES)
                } else {
                    current.dashCharges
                },
                mudLeft = step.board.mudCount()
            )
        }
    }

    private suspend fun ensurePlayable() {
        var guard = 0
        while (guard < GameConfig.MAX_RESHUFFLES && engine.countSwaps(_state.value.board) == 0) {
            val shuffled = engine.generateBoard.reshuffle(_state.value.board, spec.colors, random)
            _state.update { it.copy(board = shuffled) }
            showBanner(Banner.RESHUFFLED)
            delay(GameConfig.BANNER_MS)
            guard += 1
        }
    }

    private fun showBanner(banner: Banner) {
        bannerJob?.cancel()
        _state.update { it.copy(banner = banner) }
        bannerJob = viewModelScope.launch {
            delay(GameConfig.BANNER_MS)
            _state.update { it.copy(banner = Banner.NONE) }
        }
    }

    private fun armBackstop() {
        backstop?.cancel()
        if (ended) return
        backstop = viewModelScope.launch {
            delay(GameConfig.IDLE_BACKSTOP_MS)
            endRound(RoundOutcome.DUSK)
        }
    }

    private fun goalsMet(): Boolean {
        val current = _state.value
        return current.eastWest >= current.eastWestTarget &&
            current.northSouth >= current.northSouthTarget &&
            current.crossingsBroken >= current.crossingsTarget
    }

    private fun endRound(outcome: RoundOutcome) {
        if (ended) return
        ended = true
        backstop?.cancel()
        bannerJob?.cancel()
        val current = _state.value
        val finalScore = engine.scoreRound(outcome, current.score, current.moves)
        val newBest = finalScore > progress.bestScore()
        progress.saveBestScore(finalScore)
        progress.saveSectionBest(spec.index, finalScore)
        progress.addTotals(current.lanes, current.crossingsBroken)
        if (outcome == RoundOutcome.SECTION_OPENED) {
            progress.unlockSection(min(spec.index + 1, SampleData.sections.size - 1))
        }
        _state.update {
            it.copy(score = finalScore, busy = true, finished = true, banner = Banner.NONE)
        }
        viewModelScope.launch {
            summaries.send(
                RoundSummary(
                    outcome = outcome,
                    sectionIndex = spec.index,
                    score = finalScore,
                    lanes = current.lanes,
                    crossings = current.crossingsBroken,
                    bestChain = current.bestChain,
                    newBest = newBest
                )
            )
        }
    }

    private fun adjacent(board: Board, first: Int, second: Int): Boolean {
        val rowA = first / board.cols
        val colA = first % board.cols
        val rowB = second / board.cols
        val colB = second % board.cols
        val rowGap = if (rowA > rowB) rowA - rowB else rowB - rowA
        val colGap = if (colA > colB) colA - colB else colB - colA
        return rowGap + colGap == 1
    }
}
