package com.cemkude2.wowrir.domain.model

data class CascadeStep(
    val board: Board,
    val step: Int,
    val clearedTiles: Int,
    val eastWestLanes: Int,
    val northSouthLanes: Int,
    val crossingsBroken: Int,
    val mudStripped: Int,
    val points: Int
)

data class GeneratedBoard(
    val board: Board,
    val seed: Long
)
