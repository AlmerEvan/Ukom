package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.repository.AuthRepository
import com.example.filmversefe.data.repository.PasswordResetResult
import com.example.filmversefe.ui.utils.Validators
import kotlinx.coroutines.launch

/**
 * ViewModel alur lupa password:
 * 1. [Step.EMAIL]   -> kirim kode OTP ke email terdaftar
 * 2. [Step.OTP]     -> verifikasi 6 digit kode, dapat reset token
 * 3. [Step.NEW_PASSWORD] -> simpan password baru
 */
class ForgotPasswordViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    enum class Step { EMAIL, OTP, NEW_PASSWORD }

    var step by mutableStateOf(Step.EMAIL)
        private set

    var email by mutableStateOf("")
        private set

    var otp by mutableStateOf("")
        private set

    var newPassword by mutableStateOf("")
        private set

    var confirmPassword by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var infoMessage by mutableStateOf<String?>(null)
        private set

    /** True setelah password berhasil diganti (UI menampilkan layar sukses). */
    var isCompleted by mutableStateOf(false)
        private set

    private var resetToken: String? = null

    fun updateEmail(value: String) {
        email = value
        errorMessage = null
    }

    fun updateOtp(value: String) {
        otp = value.filter { it.isDigit() }.take(6)
        errorMessage = null
    }

    fun updateNewPassword(value: String) {
        newPassword = value
        errorMessage = null
    }

    fun updateConfirmPassword(value: String) {
        confirmPassword = value
        errorMessage = null
    }

    fun clearMessages() {
        errorMessage = null
        infoMessage = null
    }

    /** Kembali satu langkah (dipakai tombol back di top bar). */
    fun goBack(): Boolean {
        return when (step) {
            Step.EMAIL -> false
            Step.OTP -> {
                step = Step.EMAIL
                otp = ""
                clearMessages()
                true
            }
            Step.NEW_PASSWORD -> {
                step = Step.OTP
                newPassword = ""
                confirmPassword = ""
                clearMessages()
                true
            }
        }
    }

    /**
     * Kirim (atau kirim ulang) kode OTP reset password.
     */
    fun sendOtp() {
        val trimmedEmail = email.trim()

        if (trimmedEmail.isEmpty()) {
            errorMessage = "Email cannot be empty."
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches()) {
            errorMessage = "Enter a valid email address."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            infoMessage = null

            when (val result = repository.requestPasswordReset(trimmedEmail)) {
                is PasswordResetResult.OtpSent -> {
                    email = result.email
                    infoMessage = result.message
                    step = Step.OTP
                    otp = ""
                }
                is PasswordResetResult.Failure -> errorMessage = result.message
                else -> errorMessage = "Failed to send the verification code. Try again."
            }

            isLoading = false
        }
    }

    /**
     * Verifikasi kode OTP; bila valid lanjut ke langkah password baru.
     */
    fun verifyOtp() {
        if (otp.length != 6) {
            errorMessage = "Enter the 6-digit code from your email."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            when (val result = repository.verifyPasswordResetOtp(email, otp)) {
                is PasswordResetResult.Verified -> {
                    resetToken = result.resetToken
                    infoMessage = result.message
                    step = Step.NEW_PASSWORD
                }
                is PasswordResetResult.Failure -> errorMessage = result.message
                else -> errorMessage = "Failed to verify the code. Try again."
            }

            isLoading = false
        }
    }

    /**
     * Simpan password baru memakai reset token.
     */
    fun submitNewPassword() {
        val token = resetToken
        if (token.isNullOrBlank()) {
            errorMessage = "Your verification session expired. Please start again."
            step = Step.EMAIL
            return
        }
        // Password: minimal 6 karakter serta gabungan huruf, angka, dan simbol.
        Validators.passwordProblem(newPassword)?.let { problem ->
            errorMessage = "Cannot continue: $problem."
            return
        }
        if (newPassword != confirmPassword) {
            errorMessage = "Cannot continue: password confirmation does not match."
            return
        }

        viewModelScope.launch {
            isLoading = true
            errorMessage = null

            when (val result = repository.resetPassword(email, token, newPassword)) {
                is PasswordResetResult.Completed -> {
                    infoMessage = result.message
                    isCompleted = true
                }
                is PasswordResetResult.Failure -> errorMessage = result.message
                else -> errorMessage = "Failed to update the password. Try again."
            }

            isLoading = false
        }
    }
}

/**
 * Factory sederhana untuk [ForgotPasswordViewModel].
 */
class ForgotPasswordViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ForgotPasswordViewModel(repository) as T
    }
}
