package com.cemkude2.wowrir.domain.usecase

import com.cemkude2.wowrir.core.config.GameConfig
import com.cemkude2.wowrir.domain.model.RoundOutcome

class ScoreRoundUseCase {

    operator fun invoke(outcome: RoundOutcome, baseScore: Int, movesLeft: Int): Int {
        if (outcome != RoundOutcome.SECTION_OPENED) return baseScore
        return baseScore + GameConfig.SECTION_BONUS + GameConfig.MOVE_LEFT_BONUS * movesLeft
    }

    fun laneAndCrossingPoints(lanes: Int, crossings: Int): Int =
        lanes * GameConfig.LANE_BONUS + crossings * GameConfig.CROSSING_BONUS
}
