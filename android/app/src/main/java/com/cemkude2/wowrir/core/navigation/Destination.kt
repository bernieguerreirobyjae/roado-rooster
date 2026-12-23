package com.cemkude2.wowrir.core.navigation

import com.cemkude2.wowrir.domain.model.RoundOutcome

sealed interface Screen {

    data object Splash : Screen

    data object Menu : Screen

    data object Trail : Screen

    data class Game(val sectionIndex: Int, val attempt: Int) : Screen

    data class GameOver(
        val outcome: RoundOutcome,
        val sectionIndex: Int,
        val score: Int,
        val lanes: Int,
        val crossings: Int,
        val bestChain: Int,
        val newBest: Boolean
    ) : Screen
}
