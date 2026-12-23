package com.cemkude2.wowrir.presentation.app

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cemkude2.wowrir.core.di.ServiceLocator
import com.cemkude2.wowrir.core.navigation.Screen
import com.cemkude2.wowrir.presentation.game.GameScreen
import com.cemkude2.wowrir.presentation.gameover.GameOverScreen
import com.cemkude2.wowrir.presentation.map.MapPanel
import com.cemkude2.wowrir.presentation.menu.MenuScreen
import com.cemkude2.wowrir.presentation.splash.SplashScreen

@Composable
fun AppRoot() {
    val appViewModel: AppViewModel = viewModel(factory = ServiceLocator.factory)
    val screen by appViewModel.screen.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = true) {
        if (!appViewModel.back()) {
            (context as? Activity)?.finish()
        }
    }

    AnimatedContent(
        targetState = screen,
        transitionSpec = {
            fadeIn(animationSpec = tween(420)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "appScreen",
        modifier = Modifier.fillMaxSize()
    ) { current ->
        Box(modifier = Modifier.fillMaxSize()) {
            when (current) {
                is Screen.Splash -> SplashScreen(
                    onFinished = { appViewModel.finishSplash() }
                )

                is Screen.Menu -> MenuScreen(
                    onPlay = { sectionIndex -> appViewModel.startSection(sectionIndex) },
                    onMap = { appViewModel.openTrail() }
                )

                is Screen.Trail -> MapPanel(
                    onBack = { appViewModel.back() },
                    onStart = { sectionIndex -> appViewModel.startSection(sectionIndex) }
                )

                is Screen.Game -> GameScreen(
                    sectionIndex = current.sectionIndex,
                    attempt = current.attempt,
                    onFinished = { summary ->
                        appViewModel.showResult(
                            outcome = summary.outcome,
                            sectionIndex = summary.sectionIndex,
                            score = summary.score,
                            lanes = summary.lanes,
                            crossings = summary.crossings,
                            bestChain = summary.bestChain,
                            newBest = summary.newBest
                        )
                    },
                    onMenu = { appViewModel.showMenu() }
                )

                is Screen.GameOver -> GameOverScreen(
                    outcome = current.outcome,
                    sectionIndex = current.sectionIndex,
                    score = current.score,
                    lanes = current.lanes,
                    crossings = current.crossings,
                    bestChain = current.bestChain,
                    newBest = current.newBest,
                    onPlayAgain = { appViewModel.replaySection(current.sectionIndex) },
                    onMap = { appViewModel.showTrail() },
                    onMenu = { appViewModel.showMenu() }
                )
            }
        }
    }
}
