package com.example.filmversefe.data.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

@Serializable
data class RegisterOtpRequest(
    @SerialName("email") val email: String,
    @SerialName("name") val name: String? = null,
    @SerialName("password") val password: String? = null,
    @SerialName("captcha_token") val captchaToken: String? = null
)

@Serializable
data class VerifyOtpRequest(
    @SerialName("email") val email: String,
    @SerialName("otp") val otp: String,
    @SerialName("name") val name: String? = null,
    @SerialName("password") val password: String? = null
)

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    @SerialName("password") val password: String? = null,
    @SerialName("captcha_token") val captchaToken: String
)

@Serializable
data class ForgotPasswordRequest(
    @SerialName("email") val email: String
)

@Serializable
data class VerifyResetOtpRequest(
    @SerialName("email") val email: String,
    @SerialName("otp") val otp: String
)

@Serializable
data class ResetPasswordRequest(
    @SerialName("email") val email: String,
    @SerialName("reset_token") val resetToken: String,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String
)

/** Response untuk verifikasi OTP reset password (berisi token reset). */
@Serializable
data class PasswordResetOtpResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("reset_token") val resetToken: String? = null,
    @SerialName("expires_in") val expiresIn: Int = 15,
    @SerialName("debug_otp") val debugOtp: String? = null
)

@Serializable
data class GoogleLoginRequest(
    @SerialName("id_token") val idToken: String? = null,
    @SerialName("email") val email: String,
    @SerialName("name") val name: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("google_id") val googleId: String? = null,
    @SerialName("captcha_token") val captchaToken: String
)

@Serializable
data class RegisterCinemaOwnerRequest(
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("password") val password: String,
    @SerialName("password_confirmation") val passwordConfirmation: String,
    @SerialName("cinema_name") val cinemaName: String,
    @SerialName("address") val address: String,
    @SerialName("city") val city: String,
    @SerialName("phone") val phone: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("captcha_token") val captchaToken: String
)

@Serializable
data class AuthResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("token") val token: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("role") val role: String = "user",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("application_status") val applicationStatus: String? = null,
    @SerialName("cinema_id") val cinemaId: Int? = null,
    @SerialName("cinema_name") val cinemaName: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("account_status") val accountStatus: String? = null,
    @SerialName("user") val user: UserDto? = null,
    @SerialName("debug_otp") val debugOtp: String? = null,
    @SerialName("otp_required") val otpRequired: Boolean = false
)

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("bio") val bio: String? = null,
    @SerialName("profile_visibility") val profileVisibility: String? = null,
    @SerialName("role") val role: String = "user",
    @SerialName("is_active") val isActive: Boolean = true,
    @SerialName("application_status") val applicationStatus: String? = null,
    @SerialName("cinema_id") val cinemaId: Int? = null,
    @SerialName("cinema_name") val cinemaName: String? = null,
    @SerialName("rejection_reason") val rejectionReason: String? = null,
    @SerialName("favorite_count") val favoriteCount: Int = 0,
    @SerialName("watchlist_count") val watchlistCount: Int = 0,
    @SerialName("watched_count") val watchedCount: Int = 0,
    @SerialName("review_count") val reviewCount: Int = 0,
    @SerialName("following_count") val followingCount: Int = 0,
    @SerialName("follower_count") val followerCount: Int = 0,
    @SerialName("blocked_count") val blockedCount: Int = 0,
    @SerialName("provider") val provider: String? = null,
    @SerialName("has_password") val hasPassword: Boolean = true
)

interface AuthApiService {

    @POST("auth/register-otp")
    suspend fun registerOtp(@Body request: RegisterOtpRequest): AuthResponse

    @POST("auth/verify-otp")
    suspend fun verifyOtp(@Body request: VerifyOtpRequest): AuthResponse

    @POST("auth/resend-otp")
    suspend fun resendOtp(@Body request: RegisterOtpRequest): AuthResponse

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    @POST("auth/forgot-password")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): AuthResponse

    @POST("auth/verify-reset-otp")
    suspend fun verifyResetOtp(@Body request: VerifyResetOtpRequest): PasswordResetOtpResponse

    @POST("auth/reset-password")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): AuthResponse

    @POST("auth/register/cinema-owner")
    suspend fun registerCinemaOwner(@Body request: RegisterCinemaOwnerRequest): AuthResponse

    @POST("auth/google")
    suspend fun googleLogin(@Body request: GoogleLoginRequest): AuthResponse

    @POST("auth/logout")
    suspend fun logout(): AuthResponse

    @GET("auth/me")
    suspend fun getMe(): AuthResponse

    @Multipart
    @POST("auth/profile")
    suspend fun updateProfile(
        @Part("name") name: RequestBody?,
        @Part("bio") bio: RequestBody?,
        @Part avatar: MultipartBody.Part?,
        @Part("visibility") visibility: RequestBody? = null
    ): AuthResponse
}
