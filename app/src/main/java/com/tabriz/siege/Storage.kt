package com.tabriz.siege

import android.content.Context

class Store(context: Context) {
    private val prefs = context.getSharedPreferences("tabriz_siege", Context.MODE_PRIVATE)

    fun loadSettings(): Settings =
        prefs.getString("settings", null)?.let { Codec.decodeSettings(it) } ?: Settings()

    fun saveSettings(s: Settings) = prefs.edit().putString("settings", Codec.encode(s)).apply()

    fun loadGame(): Game? = prefs.getString("game", null)?.let { Codec.decodeGame(it) }

    fun saveGame(g: Game?) {
        val e = prefs.edit()
        if (g == null) e.remove("game") else e.putString("game", Codec.encode(g))
        e.apply()
    }
}
