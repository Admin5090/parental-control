package com.example.parentcontrol

import android.content.Context
import android.content.SharedPreferences

object PrefHelper {
    private const val NAME = "parent_prefs"
    private fun prefs(c: Context): SharedPreferences =
        c.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun getPin(c: Context): String? = prefs(c).getString("pin", null)
    fun setPin(c: Context, pin: String) = prefs(c).edit().putString("pin", pin).apply()
    fun hasPin(c: Context): Boolean = getPin(c) != null

    fun getLocked(c: Context): MutableSet<String> =
        prefs(c).getStringSet("locked", mutableSetOf())?.toMutableSet() ?: mutableSetOf()

    fun setLocked(c: Context, set: Set<String>) =
        prefs(c).edit().putStringSet("locked", set).apply()

    fun isUnlockedUntil(c: Context, pkg: String): Boolean {
        val until = prefs(c).getLong("unlock_$pkg", 0)
        return System.currentTimeMillis() < until
    }
    fun unlockTemp(c: Context, pkg: String, minutes: Int = 5) {
        prefs(c).edit().putLong("unlock_$pkg",
            System.currentTimeMillis() + minutes * 60_000L).apply()
    }
}
