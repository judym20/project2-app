package com.example.project2app

import android.content.Context

object AppPreferences {

    private const val PREF_NAME = "color_app_prefs"
    private const val KEY_SEASON = "saved_season"

    fun saveSeason(context: Context, season: String) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SEASON, season).apply()
    }

    fun getSeason(context: Context): String? {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_SEASON, null)
    }

    fun clearSeason(context: Context) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_SEASON).apply()
    }
}