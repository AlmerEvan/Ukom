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
        private const val KEY_USERNAME = "username"
        private const val KEY_EMAIL = "email"
        private const val KEY_RECENTLY_VIEWED = "recently_viewed"
        private const val KEY_SEARCH_HISTORY = "search_history"
    }
    
    // Authentication State
    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
        set(value) = prefs.edit { putBoolean(KEY_IS_LOGGED_IN, value) }
    
    var username: String?
        get() = prefs.getString(KEY_USERNAME, null)
        set(value) = prefs.edit { putString(KEY_USERNAME, value) }
    
    var email: String?
        get() = prefs.getString(KEY_EMAIL, null)
        set(value) = prefs.edit { putString(KEY_EMAIL, value) }
    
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
    fun login(username: String, email: String) {
        isLoggedIn = true
        this.username = username
        this.email = email
    }
    
    /**
     * Logout and clear user data
     */
    fun logout() {
        isLoggedIn = false
        username = null
        email = null
        // Keep local data (favorites, watchlist) but clear session
    }
    
    /**
     * Add a movie to recently viewed
     */
    fun addToRecentlyViewed(filmId: String) {
        val current = recentlyViewedIds.toMutableList()
        current.remove(filmId) // Remove if exists
        current.add(0, filmId) // Add to front
        recentlyViewedIds = current
    }
    
    /**
     * Add to search history
     */
    fun addToSearchHistory(query: String) {
        if (query.isBlank()) return
        val current = searchHistory.toMutableList()
        current.remove(query) // Remove if exists
        current.add(0, query) // Add to front
        searchHistory = current
    }
    
    /**
     * Clear search history
     */
    fun clearSearchHistory() {
        searchHistory = emptyList()
    }
}
