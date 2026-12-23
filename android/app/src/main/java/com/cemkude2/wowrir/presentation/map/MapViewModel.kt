package com.cemkude2.wowrir.presentation.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cemkude2.wowrir.data.sample.SampleData
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MapViewModel(private val progress: ProgressRepository) : ViewModel() {

    private val _state = MutableStateFlow(MapUiState())
    val state: StateFlow<MapUiState> = _state.asStateFlow()

    private var noticeJob: Job? = null

    init {
        refresh()
    }

    fun refresh() {
        val highest = progress.highestSection().coerceIn(0, SampleData.sections.size - 1)
        val sections = SampleData.sections.map { spec ->
            MapSectionUi(
                index = spec.index,
                nameRes = spec.nameRes,
                flavourRes = spec.flavourRes,
                unlocked = spec.index <= highest,
                current = spec.index == highest,
                best = progress.sectionBest(spec.index),
                eastWest = spec.eastWest,
                northSouth = spec.northSouth,
                crossings = spec.crossings
            )
        }
        _state.update {
            it.copy(
                sections = sections,
                selected = highest,
                highest = highest,
                sectionCount = sections.size,
                lockedNotice = false,
                shakeIndex = -1
            )
        }
    }

    fun select(index: Int) {
        val section = _state.value.sections.getOrNull(index) ?: return
        if (section.unlocked) {
            noticeJob?.cancel()
            _state.update { it.copy(selected = index, lockedNotice = false, shakeIndex = -1) }
        } else {
            _state.update {
                it.copy(
                    lockedNotice = true,
                    shakeIndex = index,
                    shakeToken = it.shakeToken + 1
                )
            }
            noticeJob?.cancel()
            noticeJob = viewModelScope.launch {
                delay(NOTICE_MS)
                _state.update { it.copy(lockedNotice = false, shakeIndex = -1) }
            }
        }
    }

    override fun onCleared() {
        noticeJob?.cancel()
        super.onCleared()
    }

    private companion object {
        const val NOTICE_MS = 2000L
    }
}
