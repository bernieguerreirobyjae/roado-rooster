package com.cemkude2.wowrir.presentation.menu

data class MenuUiState(
    val bestScore: Int = 0,
    val currentSection: Int = 0,
    val sectionCount: Int = 6,
    val totalLanes: Int = 0,
    val symbolsEnabled: Boolean = false,
    val rulesVisible: Boolean = false
)
