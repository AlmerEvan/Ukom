package com.example.filmversefe.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * User Preferences Manager
 * Handles local storage for user authentication state and data
 */
class UserPreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "filmverse_user_prefs",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_AVATAR_URL = "avatar_url"
        private const val KEY_BIO = "bio"
        private const val KEY_RECENTLY_VIEWED = "recently_viewed"
        private const val KEY_SEARCH_HISTORY = "search_history"
    }

    // Authentication State
    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit { putBoolean(KEY_IS_LOGGED_IN, value) }

    var userId: String?
        get() = prefs.getString(KEY_USER_ID, null)
        set(value) = prefs.edit { putString(KEY_USER_ID, value) }

    var username: String?
        get() = prefs.getString(KEY_USERNAME, null)
        set(value) = prefs.edit { putString(KEY_USERNAME, value) }

    var email: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit { putString(KEY_EMAIL, value) }

    var authToken: String?
        get() = prefs.getString(KEY_AUTH_TOKEN, null)
        set(value) = prefs.edit { putString(KEY_AUTH_TOKEN, value) }

    var avatarUrl: String?
        get() = prefs.getString(KEY_AVATAR_URL, null)
        set(value) = prefs.edit { putString(KEY_AVATAR_URL, value) }

    var bio: String
        get() = prefs.getString(KEY_BIO, "None") ?: "None"
        set(value) = prefs.edit { putString(KEY_BIO, value) }

    // Recently Viewed Movies (stored as comma-separated IDs)
    var recentlyViewedIds: List<String>
        get() {
            val idsString = prefs.getString(KEY_RECENTLY_VIEWED, "") ?: ""
            return if (idsString.isEmpty()) emptyList() else idsString.split(",")
        }
        set(value) {
            val idsString = value.take(10).joinToString(",") // Keep last 10
            prefs.edit { putString(KEY_RECENTLY_VIEWED, idsString) }
        }
    
    // Search History (stored as comma-separated queries)
    var searchHistory: List<String>
        get() {
            val historyString = prefs.getString(KEY_SEARCH_HISTORY, "") ?: ""
            return if (historyString.isEmpty()) emptyList() else historyString.split("|||")
        }
        set(value) {
            val historyString = value.take(20).joinToString("|||") // Keep last 20
            prefs.edit { putString(KEY_SEARCH_HISTORY, historyString) }
        }
    
    /**
     * Perform login (dummy) dan simpan sesi secara lokal
     *
     * Sesi tersimpan di SharedPreferences sehingga tetap aktif setelah
     * aplikasi ditutup.
     *
     * @param username Nama pengguna yang ditampilkan di halaman Profile
     * @param email Email pengguna yang sedang login
     */
    fun login(id: String, username: String, email: String, token: String? = null, avatarUrl: String? = null, bio: String = "None") {
        isLoggedIn = true
        this.userId = id
        this.username = username
        this.email = email
        this.authToken = token
        this.avatarUrl = avatarUrl
        this.bio = bio
    }

    fun login(username: String, email: String) {
        login(
            id = "user_${email.hashCode().toUInt().toString(16)}",
            username = username,
            email = email,
            token = null
        )
    }

    /**
     * Logout and clear user data
     */
    fun logout() {
        isLoggedIn = false
        userId = null
        username = null
        email = null
        authToken = null
        avatarUrl = null
        bio = "None"
    }
}
