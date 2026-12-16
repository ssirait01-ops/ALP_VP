package com.bruce.alp.data.remote

import android.content.Context
import android.content.SharedPreferences

/** Menyimpan token login (JWT) dari backend supaya tetap ada setelah aplikasi ditutup. */
object TokenStore {

    private const val PREFS = "auth"
    private const val KEY_TOKEN = "token"

    private var prefs: SharedPreferences? = null

    fun init(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    fun get(): String? = prefs?.getString(KEY_TOKEN, null)

    fun save(token: String) {
        prefs?.edit()?.putString(KEY_TOKEN, token)?.apply()
    }

    fun clear() {
        prefs?.edit()?.remove(KEY_TOKEN)?.apply()
    }
}
