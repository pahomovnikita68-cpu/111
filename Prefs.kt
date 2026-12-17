package ru.bmz.zayavki.util

import android.content.Context

object Prefs {
    private const val FILE = "settings"
    private const val KEY_EXECUTOR = "executor"

    fun isExecutor(ctx: Context): Boolean =
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).getBoolean(KEY_EXECUTOR, false)

    fun setExecutor(ctx: Context, value: Boolean) {
        ctx.getSharedPreferences(FILE, Context.MODE_PRIVATE).edit().putBoolean(KEY_EXECUTOR, value).apply()
    }
}
