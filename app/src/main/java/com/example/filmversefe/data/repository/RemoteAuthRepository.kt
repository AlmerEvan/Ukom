package com.example.filmversefe.data.repository

import android.content.Context
import com.example.filmversefe.data.api.AuthApiService
import com.example.filmversefe.data.api.AuthResponse
import com.example.filmversefe.data.api.GoogleLoginRequest
import com.example.filmversefe.data.api.LoginRequest
import com.example.filmversefe.data.api.RegisterOtpRequest
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.VerifyOtpRequest
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.AuthUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.util.Locale

/**
 * Real Backend Authentication Repository
 * Single Source of Truth for Auth & Session
 */
class RemoteAuthRepository(
    context: Context,
    private val authApi: AuthApiService = RetrofitClient.getAuthApiService()
) : AuthRepository {

    private val userPreferences = UserPreferences(context.applicationContext)

    override suspend fun loginWithEmail(email: String): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.login(LoginRequest(email = normalized))
            val userDto = response.user
            if (response.success && userDto != null) {
                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None"
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Login failed. Please check your email.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun registerWithOtp(name: String, email: String): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.registerOtp(
                RegisterOtpRequest(email = normalized, name = name.trim())
            )
            if (response.success) {
                val msg = if (!response.debugOtp.isNullOrBlank()) {
                    "${response.message ?: "Kode verifikasi dikirim"} [OTP: ${response.debugOtp}]"
                } else {
                    response.message ?: "Kode verifikasi dikirim ke $normalized"
                }
                AuthResult.OtpSent(
                    email = normalized,
                    message = msg
                )
            } else {
                AuthResult.Failure(response.message ?: "Failed to send verification code.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun verifyOtp(email: String, code: String, name: String?): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.verifyOtp(
                VerifyOtpRequest(
                    email = normalized,
                    otp = code.trim(),
                    name = name?.trim()
                )
            )
            val userDto = response.user
            if (response.success && userDto != null) {
                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None"
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Invalid OTP code.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun signInWithGoogle(): AuthResult = withContext(Dispatchers.IO) {
        // Native Google Sign-In call
        try {
            val email = userPreferences.email ?: "user@gmail.com"
            val response = authApi.googleLogin(
                GoogleLoginRequest(
                    email = email,
                    name = userPreferences.username ?: "Google User"
                )
            )
            val userDto = response.user
            if (response.success && userDto != null) {
                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None"
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Google Sign-In failed.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error.")
        }
    }

    override suspend fun signInWithGoogleAccount(
        email: String,
        name: String?,
        idToken: String?,
        photoUrl: String?
    ): AuthResult = loginWithGooglePayload(idToken, email, name, photoUrl, null)

    /**
     * Real Google Sign-In with verified payload from Google Identity
     */
    suspend fun loginWithGooglePayload(
        idToken: String?,
        email: String,
        name: String?,
        photoUrl: String?,
        googleId: String?
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val response = authApi.googleLogin(
                GoogleLoginRequest(
                    idToken = idToken,
                    email = normalizeEmail(email),
                    name = name,
                    photoUrl = photoUrl,
                    googleId = googleId
                )
            )
            val userDto = response.user
            if (response.success && userDto != null) {
                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None"
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Google authentication failed.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error.")
        }
    }

    override suspend fun resendOtp(email: String): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.resendOtp(RegisterOtpRequest(email = normalized))
            if (response.success) {
                val msg = if (!response.debugOtp.isNullOrBlank()) {
                    "${response.message ?: "Kode baru dikirim"} [OTP: ${response.debugOtp}]"
                } else {
                    response.message ?: "Kode OTP baru telah dikirim ke $normalized"
                }
                AuthResult.OtpSent(
                    email = normalized,
                    message = msg
                )
            } else {
                AuthResult.Failure(response.message ?: "Failed to resend code.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error.")
        }
    }

    override fun isEmailRegistered(email: String): Boolean = false

    override fun currentUser(): AuthUser? {
        if (!userPreferences.isLoggedIn) return null
        val email = userPreferences.email ?: return null
        return AuthUser(
            id = userPreferences.userId ?: "user_${email.hashCode().toUInt().toString(16)}",
            name = userPreferences.username ?: "FilmVerse User",
            email = email
        )
    }

    override fun isLoggedIn(): Boolean = userPreferences.isLoggedIn

    override fun logout() {
        userPreferences.logout()
    }

    private fun normalizeEmail(email: String): String = email.trim().lowercase(Locale.ROOT)

    private fun extractErrorMessage(e: HttpException): String {
        return try {
            val errorJson = e.response()?.errorBody()?.string()
            if (!errorJson.isNullOrBlank()) {
                val parsed = RetrofitClient.json.decodeFromString<AuthResponse>(errorJson)
                parsed.message ?: "Server error (${e.code()})"
            } else {
                "Server error (${e.code()})"
            }
        } catch (_: Exception) {
            "Server error (${e.code()})"
        }
    }
}
