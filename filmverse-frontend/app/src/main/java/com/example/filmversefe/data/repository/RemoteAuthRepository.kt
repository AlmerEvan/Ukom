package com.example.filmversefe.data.repository

import android.content.Context
import com.example.filmversefe.data.api.AuthApiService
import com.example.filmversefe.data.api.AuthResponse
import com.example.filmversefe.data.api.ForgotPasswordRequest
import com.example.filmversefe.data.api.GoogleLoginRequest
import com.example.filmversefe.data.api.LoginRequest
import com.example.filmversefe.data.api.RegisterCinemaOwnerRequest
import com.example.filmversefe.data.api.RegisterOtpRequest
import com.example.filmversefe.data.api.ResetPasswordRequest
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.api.VerifyOtpRequest
import com.example.filmversefe.data.api.VerifyResetOtpRequest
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

    override suspend fun loginWithEmail(
        email: String,
        password: String?,
        captchaToken: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.login(
                LoginRequest(
                    email = normalized,
                    password = password,
                    captchaToken = captchaToken,
                    deviceId = userPreferences.deviceId,
                    deviceName = userPreferences.deviceName
                )
            )

            // Server meminta verifikasi OTP (perangkat baru / lama tidak dipakai).
            if (response.otpRequired) {
                val base = response.message
                    ?: "Enter the verification code we sent to $normalized."
                val message = if (!response.debugOtp.isNullOrBlank()) {
                    "$base [OTP: ${response.debugOtp}]"
                } else {
                    base
                }
                return@withContext AuthResult.OtpRequired(email = normalized, message = message)
            }

            val userDto = response.user
            if (response.success && userDto != null) {
                val role = response.role.ifBlank { userDto.role }
                val appStatus = response.applicationStatus ?: userDto.applicationStatus
                val cinemaId = response.cinemaId ?: userDto.cinemaId
                val cinemaName = response.cinemaName ?: userDto.cinemaName
                val rejectionReason = response.rejectionReason ?: userDto.rejectionReason
                val isActive = response.isActive

                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None",
                    role = role,
                    isActive = isActive,
                    applicationStatus = appStatus,
                    cinemaId = cinemaId,
                    cinemaName = cinemaName,
                    rejectionReason = rejectionReason,
                    accountStatus = response.accountStatus,
                    hasPassword = userDto.hasPassword
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email,
                        role = role,
                        isActive = isActive,
                        applicationStatus = appStatus,
                        cinemaId = cinemaId,
                        cinemaName = cinemaName,
                        rejectionReason = rejectionReason,
                        accountStatus = response.accountStatus,
                        hasPassword = userDto.hasPassword,
                        provider = userDto.provider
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

    override suspend fun registerWithOtp(
        name: String,
        email: String,
        password: String?,
        captchaToken: String
    ): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.registerOtp(
                RegisterOtpRequest(
                    email = normalized,
                    name = name.trim(),
                    password = password?.trim(),
                    captchaToken = captchaToken
                )
            )
            if (response.success) {
                val msg = if (!response.debugOtp.isNullOrBlank()) {
                    "${response.message ?: "Verification code sent"} [OTP: ${response.debugOtp}]"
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

    override suspend fun verifyOtp(email: String, code: String, name: String?, password: String?): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.verifyOtp(
                VerifyOtpRequest(
                    email = normalized,
                    otp = code.trim(),
                    name = name?.trim(),
                    password = password?.trim(),
                    deviceId = userPreferences.deviceId,
                    deviceName = userPreferences.deviceName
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
                        email = userDto.email,
                        hasPassword = userDto.hasPassword,
                        provider = userDto.provider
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
        AuthResult.Failure("Google account not selected. Please select an account.")
    }

    override suspend fun signInWithGoogleAccount(
        email: String,
        name: String?,
        idToken: String?,
        photoUrl: String?,
        captchaToken: String
    ): AuthResult = loginWithGooglePayload(idToken, email, name, photoUrl, null, captchaToken)

    /**
     * Real Google Sign-In with verified payload from Google Identity
     */
    suspend fun loginWithGooglePayload(
        idToken: String?,
        email: String,
        name: String?,
        photoUrl: String?,
        googleId: String?,
        captchaToken: String
    ): AuthResult = withContext(Dispatchers.IO) {
        try {
            val response = authApi.googleLogin(
                GoogleLoginRequest(
                    idToken = idToken,
                    email = normalizeEmail(email),
                    name = name,
                    photoUrl = photoUrl,
                    googleId = googleId,
                    captchaToken = captchaToken
                )
            )
            val userDto = response.user
            if (response.success && userDto != null) {
                val role = response.role.ifBlank { userDto.role }
                val appStatus = response.applicationStatus ?: userDto.applicationStatus
                val cinemaId = response.cinemaId ?: userDto.cinemaId
                val cinemaName = response.cinemaName ?: userDto.cinemaName
                val rejectionReason = response.rejectionReason ?: userDto.rejectionReason
                val isActive = response.isActive

                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None",
                    role = role,
                    isActive = isActive,
                    applicationStatus = appStatus,
                    cinemaId = cinemaId,
                    cinemaName = cinemaName,
                    rejectionReason = rejectionReason,
                    accountStatus = response.accountStatus,
                    hasPassword = userDto.hasPassword
                )
                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email,
                        role = role,
                        isActive = isActive,
                        applicationStatus = appStatus,
                        cinemaId = cinemaId,
                        cinemaName = cinemaName,
                        rejectionReason = rejectionReason,
                        accountStatus = response.accountStatus,
                        hasPassword = userDto.hasPassword,
                        provider = userDto.provider
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Google authentication failed.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Google authentication failed.")
        }
    }

    override suspend fun resendOtp(email: String, captchaToken: String): AuthResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.resendOtp(
                RegisterOtpRequest(email = normalized, captchaToken = captchaToken)
            )
            if (response.success) {
                val msg = if (!response.debugOtp.isNullOrBlank()) {
                    "${response.message ?: "A new code has been sent"} [OTP: ${response.debugOtp}]"
                } else {
                    response.message ?: "A new OTP code has been sent to $normalized"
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

    override suspend fun requestPasswordReset(email: String): PasswordResetResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.forgotPassword(ForgotPasswordRequest(email = normalized))
            if (response.success) {
                val base = response.message ?: "A verification code has been sent to $normalized."
                // Pada mode debug kode OTP ikut ditampilkan supaya reset tetap
                // bisa dilanjutkan ketika email tidak berhasil dikirim.
                val message = if (!response.debugOtp.isNullOrBlank()) {
                    "$base [OTP: ${response.debugOtp}]"
                } else {
                    base
                }
                PasswordResetResult.OtpSent(email = normalized, message = message)
            } else {
                PasswordResetResult.Failure(response.message ?: "Failed to send the verification code.")
            }
        } catch (e: HttpException) {
            PasswordResetResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            PasswordResetResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun verifyPasswordResetOtp(email: String, code: String): PasswordResetResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.verifyResetOtp(
                VerifyResetOtpRequest(email = normalized, otp = code.trim())
            )
            val token = response.resetToken
            if (response.success && !token.isNullOrBlank()) {
                PasswordResetResult.Verified(
                    resetToken = token,
                    message = response.message ?: "Code verified. Create your new password."
                )
            } else {
                PasswordResetResult.Failure(response.message ?: "Incorrect or expired code.")
            }
        } catch (e: HttpException) {
            PasswordResetResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            PasswordResetResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun resetPassword(
        email: String,
        resetToken: String,
        newPassword: String
    ): PasswordResetResult = withContext(Dispatchers.IO) {
        val normalized = normalizeEmail(email)
        try {
            val response = authApi.resetPassword(
                ResetPasswordRequest(
                    email = normalized,
                    resetToken = resetToken,
                    password = newPassword,
                    passwordConfirmation = newPassword
                )
            )
            if (response.success) {
                PasswordResetResult.Completed(
                    response.message ?: "Password updated. Please sign in with your new password."
                )
            } else {
                PasswordResetResult.Failure(response.message ?: "Failed to update the password.")
            }
        } catch (e: HttpException) {
            PasswordResetResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            PasswordResetResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun registerCinemaOwner(request: RegisterCinemaOwnerRequest): AuthResult = withContext(Dispatchers.IO) {
        try {
            val response = authApi.registerCinemaOwner(request)
            val userDto = response.user
            if (response.success && userDto != null) {
                val role = response.role.ifBlank { userDto.role }
                val appStatus = response.applicationStatus ?: userDto.applicationStatus ?: "pending"
                val cinemaName = response.cinemaName ?: userDto.cinemaName ?: request.cinemaName
                val cinemaId = response.cinemaId ?: userDto.cinemaId
                val rejectionReason = response.rejectionReason ?: userDto.rejectionReason
                val isActive = response.isActive

                userPreferences.login(
                    id = userDto.id,
                    username = userDto.name,
                    email = userDto.email,
                    token = response.token,
                    avatarUrl = userDto.avatarUrl,
                    bio = userDto.bio ?: "None",
                    role = role,
                    isActive = isActive,
                    applicationStatus = appStatus,
                    cinemaId = cinemaId,
                    cinemaName = cinemaName,
                    rejectionReason = rejectionReason,
                    accountStatus = response.accountStatus ?: "pending_approval",
                    hasPassword = userDto.hasPassword
                )

                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email,
                        role = role,
                        isActive = isActive,
                        applicationStatus = appStatus,
                        cinemaId = cinemaId,
                        cinemaName = cinemaName,
                        rejectionReason = rejectionReason,
                        accountStatus = response.accountStatus ?: "pending_approval",
                        hasPassword = userDto.hasPassword,
                        provider = userDto.provider
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Failed to register cinema.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override suspend fun checkApplicationStatus(): AuthResult = withContext(Dispatchers.IO) {
        try {
            val response = authApi.getMe()
            val userDto = response.user
            if (response.success && userDto != null) {
                val role = response.role.ifBlank { userDto.role }
                val appStatus = response.applicationStatus ?: userDto.applicationStatus
                val cinemaId = response.cinemaId ?: userDto.cinemaId
                val cinemaName = response.cinemaName ?: userDto.cinemaName ?: userPreferences.cinemaName
                val rejectionReason = response.rejectionReason ?: userDto.rejectionReason
                val isActive = response.isActive

                userPreferences.role = role
                userPreferences.isActiveUser = isActive
                userPreferences.applicationStatus = appStatus
                userPreferences.cinemaId = cinemaId
                userPreferences.cinemaName = cinemaName
                userPreferences.rejectionReason = rejectionReason
                userPreferences.hasPassword = userDto.hasPassword

                AuthResult.Success(
                    AuthUser(
                        id = userDto.id,
                        name = userDto.name,
                        email = userDto.email,
                        role = role,
                        isActive = isActive,
                        applicationStatus = appStatus,
                        cinemaId = cinemaId,
                        cinemaName = cinemaName,
                        rejectionReason = rejectionReason,
                        accountStatus = response.accountStatus,
                        hasPassword = userDto.hasPassword,
                        provider = userDto.provider
                    )
                )
            } else {
                AuthResult.Failure(response.message ?: "Failed to update application status.")
            }
        } catch (e: HttpException) {
            AuthResult.Failure(extractErrorMessage(e))
        } catch (e: Exception) {
            AuthResult.Failure(e.localizedMessage ?: "Network error. Please check your connection.")
        }
    }

    override fun isEmailRegistered(email: String): Boolean = false

    override fun currentUser(): AuthUser? {
        if (!userPreferences.isLoggedIn) return null
        val email = userPreferences.email ?: return null
        return AuthUser(
            id = userPreferences.userId ?: "user_${email.hashCode().toUInt().toString(16)}",
            name = userPreferences.username ?: "FilmVerse User",
            email = email,
            role = userPreferences.role,
            isActive = userPreferences.isActiveUser,
            applicationStatus = userPreferences.applicationStatus,
            cinemaId = userPreferences.cinemaId,
            cinemaName = userPreferences.cinemaName,
            rejectionReason = userPreferences.rejectionReason,
            accountStatus = userPreferences.accountStatus,
            hasPassword = userPreferences.hasPassword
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
