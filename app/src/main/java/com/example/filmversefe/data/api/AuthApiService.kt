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
    @SerialName("name") val name: String? = null
)

@Serializable
data class VerifyOtpRequest(
    @SerialName("email") val email: String,
    @SerialName("otp") val otp: String,
    @SerialName("name") val name: String? = null
)

@Serializable
data class LoginRequest(
    @SerialName("email") val email: String,
    @SerialName("password") val password: String? = null
)

@Serializable
data class GoogleLoginRequest(
    @SerialName("id_token") val idToken: String? = null,
    @SerialName("email") val email: String,
    @SerialName("name") val name: String? = null,
    @SerialName("photo_url") val photoUrl: String? = null,
    @SerialName("google_id") val googleId: String? = null
)

@Serializable
data class AuthResponse(
    @SerialName("success") val success: Boolean = true,
    @SerialName("message") val message: String? = null,
    @SerialName("token") val token: String? = null,
    @SerialName("email") val email: String? = null,
    @SerialName("user") val user: UserDto? = null,
    @SerialName("debug_otp") val debugOtp: String? = null
)

@Serializable
data class UserDto(
    @SerialName("id") val id: String,
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("bio") val bio: String? = null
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
        @Part avatar: MultipartBody.Part?
    ): AuthResponse
}
