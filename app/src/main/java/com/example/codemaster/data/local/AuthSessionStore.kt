package com.example.codemaster.data.local

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight local session persistence for "Remember me" and active sign-in state.
 */
class AuthSessionStore(context: Context) {

    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun saveSession(userId: Long, email: String, rememberUser: Boolean) {
        prefs.edit().apply {
            if (rememberUser) {
                putLong(KEY_ACTIVE_USER_ID, userId)
                putString(KEY_REMEMBERED_EMAIL, email.trim().lowercase())
            } else {
                remove(KEY_ACTIVE_USER_ID)
                remove(KEY_REMEMBERED_EMAIL)
            }
            apply()
        }
    }

    fun getActiveUserId(): Long? {
        val id = prefs.getLong(KEY_ACTIVE_USER_ID, -1L)
        return if (id > 0L) id else null
    }

    fun getRememberedEmail(): String =
        prefs.getString(KEY_REMEMBERED_EMAIL, "").orEmpty()

    fun clearActiveSession() {
        prefs.edit()
            .remove(KEY_ACTIVE_USER_ID)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "codemaster_auth_session"
        const val KEY_ACTIVE_USER_ID = "active_user_id"
        const val KEY_REMEMBERED_EMAIL = "remembered_email"
    }
}
