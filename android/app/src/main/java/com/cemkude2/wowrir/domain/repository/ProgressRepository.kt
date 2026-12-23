package com.cemkude2.wowrir.domain.repository

interface ProgressRepository {
    fun bestScore(): Int
    fun saveBestScore(value: Int)
    fun highestSection(): Int
    fun unlockSection(index: Int)
    fun totalLanes(): Int
    fun totalCrossings(): Int
    fun addTotals(lanes: Int, crossings: Int)
    fun sectionBest(index: Int): Int
    fun saveSectionBest(index: Int, value: Int)
    fun symbolsEnabled(): Boolean
    fun setSymbolsEnabled(value: Boolean)
}
