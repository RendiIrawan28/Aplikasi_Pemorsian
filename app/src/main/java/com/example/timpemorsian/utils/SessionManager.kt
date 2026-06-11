package com.example.timpemorsian.utils

import android.content.Context

class SessionManager(
    context: Context
) {

    private val pref = context.getSharedPreferences(
        "PEMORSIAN_SESSION",
        Context.MODE_PRIVATE
    )

    fun saveLogin(
        id: String,
        username: String,
        nama: String,
        role: String,
        divisi: String,
        status: String
    ) {
        pref.edit()
            .putBoolean("isLogin", true)
            .putString("id", id)
            .putString("username", username)
            .putString("nama", nama)
            .putString("role", role)
            .putString("divisi",  divisi)
            .putString("status", status)
            .apply()
    }

    fun isLogin(): Boolean {
        return pref.getBoolean("isLogin", false)
    }

    fun getId(): String {
        return pref.getString("id", "") ?: ""
    }

    fun getUsername(): String {
        return pref.getString("username", "") ?: ""
    }

    fun getNama(): String {
        return pref.getString("nama", "") ?: ""
    }

    fun getRole(): String {
        return pref.getString("role", "") ?: ""
    }

    fun getDivisi(): String {
        return pref.getString("divisi", "") ?: ""
    }

    fun getStatus(): String {
        return pref.getString("status", "") ?: ""
    }

    fun logout() {
        pref.edit().clear().apply()
    }
}