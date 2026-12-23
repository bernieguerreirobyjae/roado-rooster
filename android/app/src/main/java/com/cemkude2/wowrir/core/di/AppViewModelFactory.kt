package com.cemkude2.wowrir.core.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import com.cemkude2.wowrir.presentation.app.AppViewModel
import com.cemkude2.wowrir.presentation.game.GameViewModel
import com.cemkude2.wowrir.presentation.gameover.GameOverViewModel
import com.cemkude2.wowrir.presentation.map.MapViewModel
import com.cemkude2.wowrir.presentation.menu.MenuViewModel
import com.cemkude2.wowrir.presentation.splash.SplashViewModel

class AppViewModelFactory(
    private val progress: ProgressRepository,
    private val engine: TrailEngine
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val created: ViewModel = when {
            modelClass.isAssignableFrom(AppViewModel::class.java) -> AppViewModel()
            modelClass.isAssignableFrom(SplashViewModel::class.java) -> SplashViewModel()
            modelClass.isAssignableFrom(MenuViewModel::class.java) -> MenuViewModel(progress)
            modelClass.isAssignableFrom(MapViewModel::class.java) -> MapViewModel(progress)
            modelClass.isAssignableFrom(GameViewModel::class.java) -> GameViewModel(progress, engine)
            modelClass.isAssignableFrom(GameOverViewModel::class.java) -> GameOverViewModel(progress)
            else -> throw IllegalArgumentException(modelClass.name)
        }
        @Suppress("UNCHECKED_CAST")
        return created as T
    }
}
