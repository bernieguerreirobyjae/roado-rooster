package com.cemkude2.wowrir.data.local

import android.content.Context
import android.content.SharedPreferences

class TrailPreferences(context: Context) {

    private val store: SharedPreferences =
        context.getSharedPreferences(STORE_NAME, Context.MODE_PRIVATE)

    fun readInt(key: String, fallback: Int): Int = store.getInt(key, fallback)

    fun writeInt(key: String, value: Int) {
        store.edit().putInt(key, value).apply()
    }

    fun readBoolean(key: String, fallback: Boolean): Boolean = store.getBoolean(key, fallback)

    fun writeBoolean(key: String, value: Boolean) {
        store.edit().putBoolean(key, value).apply()
    }

    companion object {
        private const val STORE_NAME = "roado_trail_progress"
        const val KEY_BEST_SCORE = "best_score"
        const val KEY_HIGHEST_SECTION = "highest_section"
        const val KEY_TOTAL_LANES = "total_lanes"
        const val KEY_TOTAL_CROSSINGS = "total_crossings"
        const val KEY_SECTION_BEST = "section_best_"
        const val KEY_SYMBOLS = "symbols_enabled"
    }
}
