package com.example.filmversefe.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.AuthUser
import kotlinx.coroutines.delay
import java.util.Locale

/**
 * Implementasi DUMMY dari [AuthRepository].
 *
 * Backend belum dibuat, jadi seluruh data akun disimpan di dalam kode:
 * - [DUMMY_ACCOUNTS] berisi contoh akun yang bisa dipakai untuk login
 * - OTP yang valid adalah [VALID_OTP_CODE] ("123456")
 * - Login Google memakai [GOOGLE_DUMMY_ACCOUNT]
 *
 * Sesi login disimpan di [UserPreferences] (SharedPreferences) supaya status
 * login tetap ada setelah aplikasi ditutup.
 *
 * TODO: ganti dengan implementasi backend (mis. Firebase Auth / REST API).
 *       Seluruh UI cukup berpindah ke repository baru tanpa perubahan layout.
 */
class FakeAuthRepository(context: Context) : AuthRepository {

    private val appContext: Context = context.applicationContext

    override val requiresCaptcha: Boolean = false

    /** Penyimpanan status login (sudah dipakai project ini). */
    private val userPreferences = UserPreferences(appContext)

    /** Penyimpanan daftar email yang sudah didaftarkan (dummy). */
    private val authPreferences = appContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    override suspend fun loginWithEmail(email: String, password: String?, captchaToken: String): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val normalized = normalizeEmail(email)

        // TODO: ganti dengan panggilan API "login" pada backend asli.
        val user = AuthUser(
            id = "user_${normalized.hashCode().toUInt().toString(16)}",
            name = findAccountName(normalized),
            email = normalized
        )
        userPreferences.login(user.id, user.name, user.email)
        return AuthResult.Success(user)
    }

    override suspend fun registerWithOtp(
        name: String,
        email: String,
        password: String?,
        captchaToken: String
    ): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val normalized = normalizeEmail(email)

        if (isEmailRegistered(normalized)) {
            return AuthResult.Failure("Email is already registered. Please sign in.")
        }

        // TODO: ganti dengan panggilan API "register" pada backend asli.
        saveRegisteredUser(name, normalized)
        return AuthResult.OtpSent(
            email = normalized,
            message = "OTP code has been sent to $normalized"
        )
    }

    override suspend fun verifyOtp(email: String, code: String, name: String?, password: String?): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val normalized = normalizeEmail(email)

        if (code.trim() != VALID_OTP_CODE) {
            return AuthResult.Failure("Incorrect OTP code. Please try again.")
        }

        val user = AuthUser(
            id = "user_${normalized.hashCode().toUInt().toString(16)}",
            name = name?.trim()?.takeIf { it.isNotEmpty() } ?: findAccountName(normalized),
            email = normalized
        )

        // TODO: ganti dengan penyimpanan token/sesi dari backend asli.
        userPreferences.login(user.id, user.name, user.email)
        return AuthResult.Success(user)
    }

    override suspend fun signInWithGoogle(): AuthResult {
        delay(SIMULATED_DELAY_MS * 2)

        // TODO: ganti dengan Google Sign-In SDK / OAuth backend.
        val account = GOOGLE_DUMMY_ACCOUNT
        val user = AuthUser(
            id = "google_${account.email.hashCode().toUInt().toString(16)}",
            name = account.name,
            email = account.email
        )
        userPreferences.login(user.id, user.name, user.email)
        return AuthResult.Success(user)
    }

    override suspend fun resendOtp(email: String, captchaToken: String): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val normalized = normalizeEmail(email)

        // TODO: ganti dengan panggilan API "resend-otp" pada backend asli.
        return AuthResult.OtpSent(
            email = normalized,
            message = "A new OTP code has been sent to $normalized"
        )
    }

    override suspend fun requestPasswordReset(email: String): PasswordResetResult {
        delay(SIMULATED_DELAY_MS)
        val normalized = normalizeEmail(email)
        return PasswordResetResult.OtpSent(
            email = normalized,
            message = "A verification code has been sent to $normalized"
        )
    }

    override suspend fun verifyPasswordResetOtp(email: String, code: String): PasswordResetResult {
        delay(SIMULATED_DELAY_MS)
        return if (code.trim().length == 6) {
            PasswordResetResult.Verified(
                resetToken = "demo_reset_token",
                message = "Code verified. Create your new password."
            )
        } else {
            PasswordResetResult.Failure("Enter the 6-digit code from your email.")
        }
    }

    override suspend fun resetPassword(
        email: String,
        resetToken: String,
        newPassword: String
    ): PasswordResetResult {
        delay(SIMULATED_DELAY_MS)
        return PasswordResetResult.Completed("Password updated. Please sign in with your new password.")
    }

    override suspend fun registerCinemaOwner(request: com.example.filmversefe.data.api.RegisterCinemaOwnerRequest): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val user = AuthUser(
            id = "user_${request.email.hashCode().toUInt().toString(16)}",
            name = request.name,
            email = request.email,
            role = "cinema_owner",
            isActive = false,
            applicationStatus = "pending",
            cinemaName = request.cinemaName
        )
        userPreferences.login(
            id = user.id,
            username = user.name,
            email = user.email,
            token = "dummy_token_${user.id}",
            role = "cinema_owner",
            isActive = false,
            applicationStatus = "pending",
            cinemaName = request.cinemaName,
            accountStatus = "pending_approval"
        )
        return AuthResult.Success(user)
    }

    override suspend fun checkApplicationStatus(): AuthResult {
        delay(SIMULATED_DELAY_MS)
        val user = currentUser() ?: return AuthResult.Failure("Session not found")
        return AuthResult.Success(user)
    }

    override fun isEmailRegistered(email: String): Boolean {
        val normalized = normalizeEmail(email)
        if (DUMMY_ACCOUNTS.any { it.email == normalized }) return true
        return registeredUsers().any { it.substringBefore('|') == normalized }
    }

    override fun currentUser(): AuthUser? {
        if (!userPreferences.isLoggedIn) return null
        val email = userPreferences.email ?: return null
        return AuthUser(
            id = "user_${email.hashCode().toUInt().toString(16)}",
            name = userPreferences.username ?: DEFAULT_USER_NAME,
            email = email
        )
    }

    override fun isLoggedIn(): Boolean = userPreferences.isLoggedIn

    override fun logout() {
        userPreferences.logout()
    }

    // ========== HELPER (internal) ==========

    private fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)

    /**
     * Mencari nama pengguna dari email yang sudah pernah didaftarkan.
     */
    private fun findAccountName(email: String): String {
        DUMMY_ACCOUNTS.firstOrNull { it.email == email }?.let { return it.name }
        return registeredUsers().firstOrNull { it.substringBefore('|') == email }
            ?.substringAfter('|')
            ?.takeIf { it.isNotBlank() }
            ?: DEFAULT_USER_NAME
    }

    /**
     * Daftar akun dummy yang sudah didaftarkan pada sesi ini.
     * Format: "email|nama"
     */
    private fun registeredUsers(): Set<String> =
        authPreferences.getStringSet(KEY_REGISTERED_USERS, emptySet()) ?: emptySet()

    private fun saveRegisteredUser(name: String, email: String) {
        val updated = registeredUsers().toMutableSet().apply {
            removeAll { it.substringBefore('|') == email }
            add("$email|${name.trim()}")
        }
        authPreferences.edit { putStringSet(KEY_REGISTERED_USERS, updated) }
    }

    companion object {

        /** Kode OTP dummy yang dianggap valid. */
        const val VALID_OTP_CODE = "123456"

        /** Jeda simulasi jaringan (ms). */
        private const val SIMULATED_DELAY_MS = 1000L

        private const val PREFS_NAME = "filmverse_auth_prefs"
        private const val KEY_REGISTERED_USERS = "registered_users"

        private const val DEFAULT_USER_NAME = "FilmVerse User"

        /** Contoh akun yang tersimpan di dalam kode. */
        val DUMMY_ACCOUNTS: List<AuthUser> = listOf(
            AuthUser(
                id = "user_1",
                name = "Demo User",
                email = "demo@movieapp.com"
            ),
            AuthUser(
                id = "user_2",
                name = "Ahmad Fauzi",
                email = "ahmad@filmverse.id"
            ),
            AuthUser(
                id = "user_3",
                name = "Siti Nurhaliza",
                email = "siti@filmverse.id"
            )
        )

        /** Akun dummy yang dipakai saat login dengan Google. */
        val GOOGLE_DUMMY_ACCOUNT = AuthUser(
            id = "google_1",
            name = "Google User",
            email = "google.user@filmverse.id"
        )
    }
}
