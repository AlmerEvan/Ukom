package com.example.filmversefe.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Satu entri riwayat pencarian: kata kunci + kategori yang dipakai saat mencari.
 * Kategori dipakai untuk label pil di daftar Recent Searches.
 */
data class SearchHistoryEntry(
    val keyword: String,
    val category: String = "All"
)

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
        private const val KEY_PROFILE_VISIBILITY = "profile_visibility"
        private const val KEY_RECENTLY_VIEWED = "recently_viewed"
        private const val KEY_SEARCH_HISTORY = "search_history"
        private const val UNIT_SEPARATOR = "\u001F"
        private const val KEY_ROLE = "user_role"
        private const val KEY_CINEMA_ID = "cinema_id"
        private const val KEY_CINEMA_NAME = "cinema_name"
        private const val KEY_APPLICATION_STATUS = "application_status"
        private const val KEY_REJECTION_REASON = "rejection_reason"
        private const val KEY_ACCOUNT_STATUS = "account_status"
        private const val KEY_IS_ACTIVE = "is_active"
        private const val KEY_FAVORITE_COUNT = "favorite_count"
        private const val KEY_WATCHLIST_COUNT = "watchlist_count"
        private const val KEY_WATCHED_COUNT = "watched_count"
        private const val KEY_REVIEW_COUNT = "review_count"
        private const val KEY_FOLLOWING_COUNT = "following_count"
        private const val KEY_FOLLOWER_COUNT = "follower_count"
        private const val KEY_BLOCKED_COUNT = "blocked_count"
        private const val KEY_HAS_PASSWORD = "has_password"
        private const val KEY_DEVICE_ID = "device_id"
        private const val KEY_DEVICE_NAME = "device_name"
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

    /** Visibilitas profil: "public" atau "private". */
    var profileVisibility: String
        get() = prefs.getString(KEY_PROFILE_VISIBILITY, "public") ?: "public"
        set(value) = prefs.edit { putString(KEY_PROFILE_VISIBILITY, value) }

    val isProfilePublic: Boolean
        get() = profileVisibility != "private"

    var role: String
        get() = prefs.getString(KEY_ROLE, "user") ?: "user"
        set(value) = prefs.edit { putString(KEY_ROLE, value) }

    var cinemaId: Int?
        get() = if (prefs.contains(KEY_CINEMA_ID)) prefs.getInt(KEY_CINEMA_ID, 0).takeIf { it > 0 } else null
        set(value) = prefs.edit {
            if (value != null && value > 0) putInt(KEY_CINEMA_ID, value) else remove(KEY_CINEMA_ID)
        }

    var cinemaName: String?
        get() = prefs.getString(KEY_CINEMA_NAME, null)
        set(value) = prefs.edit { putString(KEY_CINEMA_NAME, value) }

    var applicationStatus: String?
        get() = prefs.getString(KEY_APPLICATION_STATUS, null)
        set(value) = prefs.edit { putString(KEY_APPLICATION_STATUS, value) }

    var rejectionReason: String?
        get() = prefs.getString(KEY_REJECTION_REASON, null)
        set(value) = prefs.edit { putString(KEY_REJECTION_REASON, value) }

    var accountStatus: String?
        get() = prefs.getString(KEY_ACCOUNT_STATUS, null)
        set(value) = prefs.edit { putString(KEY_ACCOUNT_STATUS, value) }

    var isActiveUser: Boolean
        get() = prefs.getBoolean(KEY_IS_ACTIVE, true)
        set(value) = prefs.edit { putBoolean(KEY_IS_ACTIVE, value) }

    var favoriteCount: Int
        get() = prefs.getInt(KEY_FAVORITE_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_FAVORITE_COUNT, value) }

    var watchlistCount: Int
        get() = prefs.getInt(KEY_WATCHLIST_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_WATCHLIST_COUNT, value) }

    var watchedCount: Int
        get() = prefs.getInt(KEY_WATCHED_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_WATCHED_COUNT, value) }

    var reviewCount: Int
        get() = prefs.getInt(KEY_REVIEW_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_REVIEW_COUNT, value) }

    var followingCount: Int
        get() = prefs.getInt(KEY_FOLLOWING_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_FOLLOWING_COUNT, value) }

    var followerCount: Int
        get() = prefs.getInt(KEY_FOLLOWER_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_FOLLOWER_COUNT, value) }

    var blockedCount: Int
        get() = prefs.getInt(KEY_BLOCKED_COUNT, 0)
        set(value) = prefs.edit { putInt(KEY_BLOCKED_COUNT, value) }

    /**
     * False untuk akun yang masuk lewat Google dan belum pernah membuat password.
     */
    var hasPassword: Boolean
        get() = prefs.getBoolean(KEY_HAS_PASSWORD, true)
        set(value) = prefs.edit { putBoolean(KEY_HAS_PASSWORD, value) }

    suspend fun saveRole(role: String) {
        this.role = role
    }

    suspend fun saveCinemaId(cinemaId: Int?) {
        this.cinemaId = cinemaId
    }

    fun getRole(): Flow<String> = flow {
        emit(role)
    }

    fun getCinemaId(): Flow<Int?> = flow {
        emit(cinemaId)
    }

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

    /**
     * ID perangkat tetap (dibuat sekali) untuk verifikasi login.
     * Perangkat baru akan diminta kode OTP oleh server.
     */
    val deviceId: String
        get() {
            val stored = prefs.getString(KEY_DEVICE_ID, null)
            if (!stored.isNullOrBlank()) return stored

            val generated = java.util.UUID.randomUUID().toString()
            prefs.edit { putString(KEY_DEVICE_ID, generated) }
            return generated
        }

    /** Nama perangkat (mis. "Xiaomi Redmi Note 12") supaya mudah dikenali. */
    var deviceName: String
        get() = prefs.getString(KEY_DEVICE_NAME, null)
            ?: listOfNotNull(
                android.os.Build.MANUFACTURER?.takeIf { it.isNotBlank() },
                android.os.Build.MODEL?.takeIf { it.isNotBlank() }
            ).joinToString(" ").ifBlank { "Android device" }
        set(value) { prefs.edit { putString(KEY_DEVICE_NAME, value) } }

    // Search History (stored as delimiter-separated "keyword<US>category" entries)
    var searchHistory: List<String>
        get() = searchHistoryEntries.map { it.keyword }
        set(value) {
            searchHistoryEntries = value.map { SearchHistoryEntry(it) }
        }

    /**
     * Kunci penyimpanan riwayat pencarian. Riwayat disimpan terpisah untuk
     * setiap akun supaya berganti akun tidak membawa riwayat akun lain.
     */
    private fun searchHistoryKey(): String {
        val uid = userId
        return if (uid.isNullOrBlank()) KEY_SEARCH_HISTORY else "$KEY_SEARCH_HISTORY$uid"
    }

    /**
     * Riwayat pencarian lengkap dengan kategorinya. Entri lama yang belum punya
     * kategori otomatis dibaca sebagai "All".
     */
    var searchHistoryEntries: List<SearchHistoryEntry>
        get() {
            val raw = prefs.getString(searchHistoryKey(), "") ?: ""
            if (raw.isEmpty()) return emptyList()
            return raw.split("|||").mapNotNull { item ->
                if (item.isBlank()) {
                    null
                } else {
                    val parts = item.split(UNIT_SEPARATOR)
                    SearchHistoryEntry(
                        keyword = parts.first().trim(),
                        category = parts.getOrNull(1)?.takeIf { it.isNotBlank() } ?: "All"
                    )
                }
            }.filter { it.keyword.isNotEmpty() }
        }
        set(value) {
            val encoded = value
                .filter { it.keyword.isNotBlank() }
                .take(20)
                .joinToString("|||") { "${it.keyword}$UNIT_SEPARATOR${it.category}" }
            prefs.edit { putString(searchHistoryKey(), encoded) }
        }
    /**
     * Perform login dan simpan sesi secara lokal
     */
    fun login(
        id: String,
        username: String,
        email: String,
        token: String? = null,
        avatarUrl: String? = null,
        bio: String = "None",
        role: String = "user",
        isActive: Boolean = true,
        applicationStatus: String? = null,
        cinemaId: Int? = null,
        cinemaName: String? = null,
        rejectionReason: String? = null,
        accountStatus: String? = null,
        hasPassword: Boolean = true
    ) {
        isLoggedIn = true
        this.userId = id
        this.username = username
        this.email = email
        this.authToken = token
        this.avatarUrl = avatarUrl
        this.bio = bio
        this.role = role
        this.isActiveUser = isActive
        this.applicationStatus = applicationStatus
        this.cinemaId = cinemaId
        this.cinemaName = cinemaName
        this.rejectionReason = rejectionReason
        this.accountStatus = accountStatus
        this.hasPassword = hasPassword

        migrateLegacySearchHistory(id)
    }

    /**
     * Riwayat pencarian versi lama disimpan tanpa id akun. Saat akun pertama
     * kali login, riwayat itu dipindahkan ke akun tersebut lalu kunci lamanya
     * dihapus agar tidak terbawa ke akun lain.
     */
    private fun migrateLegacySearchHistory(userId: String) {
        val legacy = prefs.getString(KEY_SEARCH_HISTORY, "") ?: ""
        if (legacy.isBlank()) return

        val perUserKey = "$KEY_SEARCH_HISTORY$userId"
        if (prefs.getString(perUserKey, "").isNullOrBlank()) {
            prefs.edit {
                putString(perUserKey, legacy)
                remove(KEY_SEARCH_HISTORY)
            }
        } else {
            prefs.edit { remove(KEY_SEARCH_HISTORY) }
        }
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
        role = "user"
        isActiveUser = true
        applicationStatus = null
        cinemaId = null
        cinemaName = null
        rejectionReason = null
        accountStatus = null
        favoriteCount = 0
        watchlistCount = 0
        watchedCount = 0
        reviewCount = 0
        followingCount = 0
        followerCount = 0
        // Riwayat pencarian tidak dihapus: tersimpan terpisah per akun dan
        // akan muncul kembali saat akun yang sama login lagi.
    }

    fun isRememberSortEnabled(screenKey: String): Boolean {
        return prefs.getBoolean("remember_sort_$screenKey", false)
    }

    fun setRememberSortEnabled(screenKey: String, enabled: Boolean) {
        prefs.edit { putBoolean("remember_sort_$screenKey", enabled) }
    }

    fun getSavedSortOption(screenKey: String): String? {
        return prefs.getString("sort_option_$screenKey", null)
    }

    fun setSavedSortOption(screenKey: String, sortName: String?) {
        prefs.edit {
            if (sortName != null) {
                putString("sort_option_$screenKey", sortName)
            } else {
                remove("sort_option_$screenKey")
            }
        }
    }
}
