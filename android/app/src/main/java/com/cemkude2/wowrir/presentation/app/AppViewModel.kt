package com.cemkude2.wowrir.presentation.app

import androidx.lifecycle.ViewModel
import com.cemkude2.wowrir.core.navigation.Screen
import com.cemkude2.wowrir.domain.model.RoundOutcome
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel : ViewModel() {

    private val history = mutableListOf<Screen>()
    private var attempt = 0

    private val _screen = MutableStateFlow<Screen>(Screen.Splash)
    val screen: StateFlow<Screen> = _screen.asStateFlow()

    fun finishSplash() {
        history.clear()
        _screen.value = Screen.Menu
    }

    fun openTrail() {
        push(Screen.Trail)
    }

    fun startSection(sectionIndex: Int) {
        attempt += 1
        push(Screen.Game(sectionIndex, attempt))
    }

    fun replaySection(sectionIndex: Int) {
        attempt += 1
        _screen.value = Screen.Game(sectionIndex, attempt)
    }

    fun showResult(
        outcome: RoundOutcome,
        sectionIndex: Int,
        score: Int,
        lanes: Int,
        crossings: Int,
        bestChain: Int,
        newBest: Boolean
    ) {
        _screen.value = Screen.GameOver(
            outcome = outcome,
            sectionIndex = sectionIndex,
            score = score,
            lanes = lanes,
            crossings = crossings,
            bestChain = bestChain,
            newBest = newBest
        )
    }

    fun showTrail() {
        history.clear()
        history.add(Screen.Menu)
        _screen.value = Screen.Trail
    }

    fun showMenu() {
        history.clear()
        _screen.value = Screen.Menu
    }

    fun back(): Boolean {
        val previous = history.removeLastOrNull() ?: return false
        _screen.value = previous
        return true
    }

    private fun push(target: Screen) {
        history.add(_screen.value)
        _screen.value = target
    }
}
