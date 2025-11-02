package com.example.chatapplication

import android.content.Context
import android.content.SharedPreferences

object SavedPreference {
    private const val NAME = "ChatAppPref"
    private const val MODE = Context.MODE_PRIVATE
    private lateinit var preferences: SharedPreferences

    private val USERNAME = Pair("username", "")
    private val EMAIL = Pair("email", "")

    private fun getPreferences(context: Context): SharedPreferences {
        if (!::preferences.isInitialized) {
            preferences = context.getSharedPreferences(NAME, MODE)
        }
        return preferences
    }

    fun setUsername(context: Context, username: String) {
        getPreferences(context).edit().putString(USERNAME.first, username).apply()
    }

    fun getUsername(context: Context): String? {
        return getPreferences(context).getString(USERNAME.first, USERNAME.second)
    }

    fun setEmail(context: Context, email: String) {
        getPreferences(context).edit().putString(EMAIL.first, email).apply()
    }

    fun getEmail(context: Context): String? {
        return getPreferences(context).getString(EMAIL.first, EMAIL.second)
    }
}
