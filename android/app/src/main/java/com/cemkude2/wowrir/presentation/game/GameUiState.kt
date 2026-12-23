package com.cemkude2.wowrir.presentation.game

import com.cemkude2.wowrir.R
import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.Board
import com.cemkude2.wowrir.domain.model.RoundOutcome

enum class Banner {
    NONE,
    RESHUFFLED,
    FEED_BONUS
}

data class GameUiState(
    val board: Board = Board(GameConfig.BOARD_COLS, GameConfig.BOARD_ROWS, emptyList()),
    val sectionIndex: Int = 0,
    val sectionNameRes: Int = R.string.section_1,
    val sectionCount: Int = GameConfig.SECTION_COUNT,
    val moves: Int = 0,
    val score: Int = 0,
    val lanes: Int = 0,
    val eastWest: Int = 0,
    val eastWestTarget: Int = 0,
    val northSouth: Int = 0,
    val northSouthTarget: Int = 0,
    val crossingsBroken: Int = 0,
    val crossingsTarget: Int = 0,
    val mudLeft: Int = 0,
    val selected: Int = -1,
    val busy: Boolean = false,
    val chainStep: Int = 0,
    val bestChain: Int = 0,
    val dashCharges: Int = 0,
    val stumbleStreak: Int = 0,
    val symbols: Boolean = false,
    val banner: Banner = Banner.NONE,
    val paused: Boolean = false,
    val rulesVisible: Boolean = false,
    val finished: Boolean = false
)

data class RoundSummary(
    val outcome: RoundOutcome,
    val sectionIndex: Int,
    val score: Int,
    val lanes: Int,
    val crossings: Int,
    val bestChain: Int,
    val newBest: Boolean
)
