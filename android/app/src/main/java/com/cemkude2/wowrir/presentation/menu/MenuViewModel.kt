package com.cemkude2.wowrir.presentation.menu

import androidx.lifecycle.ViewModel
import com.cemkude2.wowrir.data.sample.SampleData
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MenuViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MenuUiState())
    val state: StateFlow<MenuUiState> = _state.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        _state.update {
            it.copy(
                bestScore = progress.bestScore(),
                currentSection = progress.highestSection().coerceIn(0, SampleData.sections.size - 1),
                sectionCount = SampleData.sections.size,
                totalLanes = progress.totalLanes(),
                symbolsEnabled = progress.symbolsEnabled()
            )
        }
    }

    fun toggleSymbols() {
        val next = !_state.value.symbolsEnabled
        progress.setSymbolsEnabled(next)
        _state.update { it.copy(symbolsEnabled = next) }
    }

    fun openRules() {
        _state.update { it.copy(rulesVisible = true) }
    }

    fun closeRules() {
        _state.update { it.copy(rulesVisible = false) }
    }
}
