package com.cemkude2.wowrir.presentation.map

data class MapSectionUi(
    val index: Int,
    val nameRes: Int,
    val flavourRes: Int,
    val unlocked: Boolean,
    val current: Boolean,
    val best: Int,
    val eastWest: Int,
    val northSouth: Int,
    val crossings: Int
)

data class MapUiState(
    val sections: List<MapSectionUi> = emptyList(),
    val selected: Int = 0,
    val highest: Int = 0,
    val sectionCount: Int = 6,
    val lockedNotice: Boolean = false,
    val shakeIndex: Int = -1,
    val shakeToken: Int = 0
)
