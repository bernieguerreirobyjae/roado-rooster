package com.cemkude2.wowrir.presentation.gameover

import androidx.lifecycle.ViewModel
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class GameOverUiState(
    val bestScore: Int = 0,
    val totalLanes: Int = 0,
    val totalCrossings: Int = 0,
    val nextUnlocked: Int = 0
)

class GameOverViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(GameOverUiState())
    val state: StateFlow<GameOverUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                bestScore = progress.bestScore(),
                totalLanes = progress.totalLanes(),
                totalCrossings = progress.totalCrossings(),
                nextUnlocked = progress.highestSection()
            )
        }
    }
}
