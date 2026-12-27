package com.thegeekeuhhhhhhhindustries.pokedle

import android.content.Context
import androidx.core.content.edit

class StatsStore(context: Context) {
    private val prefs = context.getSharedPreferences("stats", Context.MODE_PRIVATE)

    fun load() = Stats(
        wins = prefs.getInt("wins", 0),
        streak = prefs.getInt("streak", 0),
        best = prefs.getInt("best", 0),
    )

    fun save(stats: Stats) = prefs.edit {
        putInt("wins", stats.wins)
        putInt("streak", stats.streak)
        putInt("best", stats.best)
    }
}
