package com.kamilsak.mtskkursu.util

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseUser

object SharedPrefManager {

    private const val PREF_NAME =
        "com.kamilsak.mtskkursu.sharedPreferences"

    private fun prefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )
    }

    fun save(context: Context, key: String, value: String) {
        prefs(context)
            .edit()
            .putString(key, value)
            .apply()
    }

    fun getValue(
        context: Context,
        key: String
    ): String? {
        return prefs(context)
            .getString(key, null)
    }

    fun remove(
        context: Context,
        key: String
    ) {
        prefs(context)
            .edit()
            .remove(key)
            .apply()
    }

    fun clear(context: Context) {
        prefs(context)
            .edit()
            .clear()
            .apply()
    }

    fun kullaniciKaydet(context: Context, user: FirebaseUser) {
        user.phoneNumber?.let { save(context, "phone", it) }
        save(context, "uid", user.uid)
        user.email?.let { save(context, "email", it) }
        user.displayName?.let { save(context, "name", it) }
    }

}