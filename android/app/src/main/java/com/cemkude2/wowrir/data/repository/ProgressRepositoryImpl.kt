package com.cemkude2.wowrir.data.repository

import com.cemkude2.wowrir.data.local.TrailPreferences
import com.cemkude2.wowrir.domain.repository.ProgressRepository

class ProgressRepositoryImpl(private val preferences: TrailPreferences) : ProgressRepository {

    override fun bestScore(): Int = preferences.readInt(TrailPreferences.KEY_BEST_SCORE, 0)

    override fun saveBestScore(value: Int) {
        if (value > bestScore()) preferences.writeInt(TrailPreferences.KEY_BEST_SCORE, value)
    }

    override fun highestSection(): Int =
        preferences.readInt(TrailPreferences.KEY_HIGHEST_SECTION, 0)

    override fun unlockSection(index: Int) {
        if (index > highestSection()) {
            preferences.writeInt(TrailPreferences.KEY_HIGHEST_SECTION, index)
        }
    }

    override fun totalLanes(): Int = preferences.readInt(TrailPreferences.KEY_TOTAL_LANES, 0)

    override fun totalCrossings(): Int =
        preferences.readInt(TrailPreferences.KEY_TOTAL_CROSSINGS, 0)

    override fun addTotals(lanes: Int, crossings: Int) {
        preferences.writeInt(TrailPreferences.KEY_TOTAL_LANES, totalLanes() + lanes)
        preferences.writeInt(TrailPreferences.KEY_TOTAL_CROSSINGS, totalCrossings() + crossings)
    }

    override fun sectionBest(index: Int): Int =
        preferences.readInt(TrailPreferences.KEY_SECTION_BEST + index, 0)

    override fun saveSectionBest(index: Int, value: Int) {
        if (value > sectionBest(index)) {
            preferences.writeInt(TrailPreferences.KEY_SECTION_BEST + index, value)
        }
    }

    override fun symbolsEnabled(): Boolean =
        preferences.readBoolean(TrailPreferences.KEY_SYMBOLS, false)

    override fun setSymbolsEnabled(value: Boolean) {
        preferences.writeBoolean(TrailPreferences.KEY_SYMBOLS, value)
    }
}
