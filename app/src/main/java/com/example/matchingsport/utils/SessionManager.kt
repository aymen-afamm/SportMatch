package com.example.matchingsport.utils

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for managing user session data.
 * Persists user authentication state and preferences using SharedPreferences.
 */
@Singleton
class SessionManager @Inject constructor(
    @ApplicationContext context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "matchingsport_session",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_PROFILE_COMPLETE = "profile_complete"
        private const val KEY_DARK_MODE = "dark_mode"
    }

    /**
     * Saves user session data after successful login/registration.
     */
    fun saveUserSession(userId: String, email: String, name: String) {
        prefs.edit().apply {
            putString(KEY_USER_ID, userId)
            putString(KEY_USER_EMAIL, email)
            putString(KEY_USER_NAME, name)
            putBoolean(KEY_IS_LOGGED_IN, true)
            apply()
        }
    }

    /**
     * Gets the saved user ID.
     */
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    /**
     * Gets the saved user email.
     */
    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)

    /**
     * Gets the saved user name.
     */
    fun getUserName(): String? = prefs.getString(KEY_USER_NAME, null)

    /**
     * Checks if user is logged in.
     */
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    /**
     * Marks profile as complete.
     */
    fun setProfileComplete(isComplete: Boolean) {
        prefs.edit().putBoolean(KEY_PROFILE_COMPLETE, isComplete).apply()
    }

    /**
     * Checks if user profile is complete.
     */
    fun isProfileComplete(): Boolean = prefs.getBoolean(KEY_PROFILE_COMPLETE, false)

    /**
     * Sets dark mode preference.
     */
    fun setDarkMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_MODE, enabled).apply()
    }

    /**
     * Checks if dark mode is enabled.
     */
    fun isDarkMode(): Boolean = prefs.getBoolean(KEY_DARK_MODE, false)

    /**
     * Clears all session data (logout).
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}

