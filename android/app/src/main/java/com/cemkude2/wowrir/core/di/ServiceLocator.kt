package com.cemkude2.wowrir.core.di

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import com.cemkude2.wowrir.data.local.TrailPreferences
import com.cemkude2.wowrir.data.repository.ProgressRepositoryImpl
import com.cemkude2.wowrir.domain.repository.ProgressRepository
import com.cemkude2.wowrir.domain.usecase.ApplyDashUseCase
import com.cemkude2.wowrir.domain.usecase.CountProducingSwapsUseCase
import com.cemkude2.wowrir.domain.usecase.FindMatchesUseCase
import com.cemkude2.wowrir.domain.usecase.GenerateBoardUseCase
import com.cemkude2.wowrir.domain.usecase.ResolveCascadeUseCase
import com.cemkude2.wowrir.domain.usecase.ScoreRoundUseCase

class TrailEngine(
    val findMatches: FindMatchesUseCase,
    val countSwaps: CountProducingSwapsUseCase,
    val generateBoard: GenerateBoardUseCase,
    val resolveCascade: ResolveCascadeUseCase,
    val applyDash: ApplyDashUseCase,
    val scoreRound: ScoreRoundUseCase
)

object ServiceLocator {

    private var repository: ProgressRepository? = null

    val engine: TrailEngine by lazy {
        val findMatches = FindMatchesUseCase()
        val countSwaps = CountProducingSwapsUseCase(findMatches)
        TrailEngine(
            findMatches = findMatches,
            countSwaps = countSwaps,
            generateBoard = GenerateBoardUseCase(findMatches, countSwaps),
            resolveCascade = ResolveCascadeUseCase(findMatches),
            applyDash = ApplyDashUseCase(),
            scoreRound = ScoreRoundUseCase()
        )
    }

    fun initialise(context: Context) {
        if (repository == null) {
            repository = ProgressRepositoryImpl(TrailPreferences(context.applicationContext))
        }
    }

    fun progress(): ProgressRepository = checkNotNull(repository)

    val factory: ViewModelProvider.Factory
        get() = AppViewModelFactory(progress(), engine)
}
