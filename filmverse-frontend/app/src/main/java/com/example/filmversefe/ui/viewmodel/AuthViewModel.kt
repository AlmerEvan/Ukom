package com.example.filmversefe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.filmversefe.data.model.AuthUser
import com.example.filmversefe.data.repository.AuthRepository
import com.example.filmversefe.data.repository.AuthResult
import kotlinx.coroutines.launch

/**
 * Factory untuk [AuthViewModel].
 */
class AuthViewModelFactory(
    private val repository: AuthRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            return AuthViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

/**
 * ViewModel untuk seluruh alur autentikasi (login, registrasi, OTP).
 *
 * Screen tidak pernah memanggil repository secara langsung, sehingga
 * implementasi dummy dapat diganti dengan backend asli tanpa mengubah UI.
 */
class AuthViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    val requiresCaptcha: Boolean
        get() = repository.requiresCaptcha

    // ========== STATE ==========

    /** Loading state saat memanggil repository. */
    var isLoading by mutableStateOf(false)
        private set

    /** Pesan error terakhir (null = tidak ada error). */
    var errorMessage by mutableStateOf<String?>(null)
        private set

    /** Email tujuan OTP yang sedang aktif. */
    var pendingEmail by mutableStateOf<String?>(null)
        private set

    /** Nama pengguna bila alur yang aktif adalah registrasi. */
    var pendingName by mutableStateOf<String?>(null)
        private set

    /** Password sementara untuk alur registrasi OTP. */
    var pendingPassword by mutableStateOf<String?>(null)
        private set

    /**
     * Event: OTP berhasil diminta (hanya pada alur registrasi).
     *
     * Di-reset kembali ke `false` setelah navigasi selesai
     * (lihat [consumeOtpRequested]) supaya tidak memaksa navigasi berulang.
     */
    var otpRequested by mutableStateOf(false)
        private set

    /**
     * Event: autentikasi berhasil -> navigasi ke Home.
     *
     * Dipakai oleh login email, login Google, dan verifikasi OTP.
     */
    var signedIn by mutableStateOf(false)
        private set

    /** Pesan sukses terakhir (mis. "Kode OTP telah dikirim"). */
    var successMessage by mutableStateOf<String?>(null)
        private set

    // ========== ACTIONS ==========

    /**
     * Login memakai email dan password.
     *
     * Bila password benar tetapi perangkat belum dikenal (atau sudah lama
     * tidak dipakai), server meminta kode OTP dan aplikasi membuka halaman
     * verifikasi ([otpRequested]).
     */
    fun loginWithEmail(email: String, password: String? = null, captchaToken: String) {
        launchRequest {
            when (val result = repository.loginWithEmail(email, password, captchaToken)) {
                is AuthResult.Success -> {
                    signedIn = true
                }
                is AuthResult.OtpRequired -> {
                    pendingEmail = result.email
                    pendingName = null
                    pendingPassword = null
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.OtpSent -> {
                    successMessage = result.message
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /**
     * Minta OTP untuk proses registrasi (nama + email + password).
     */
    fun requestRegisterOtp(name: String, email: String, password: String? = null, captchaToken: String) {
        pendingPassword = password?.trim()?.takeIf { it.isNotEmpty() }
        launchRequest {
            when (val result = repository.registerWithOtp(name, email, password, captchaToken)) {
                is AuthResult.OtpRequired -> {
                    pendingEmail = result.email
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.OtpSent -> {
                    pendingEmail = result.email
                    pendingName = name.trim().takeIf { it.isNotEmpty() }
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.Success -> {
                    signedIn = true
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /**
     * Verifikasi kode OTP.
     *
     * @param code Kode OTP 6 digit yang dimasukkan user
     * @param email Email tujuan OTP
     * @param name Nama pengguna (hanya untuk alur registrasi)
     * @param password Password akun baru
     */
    fun verifyOtp(code: String, email: String, name: String?, password: String? = pendingPassword) {
        launchRequest {
            when (val result = repository.verifyOtp(email, code, name, password ?: pendingPassword)) {
                is AuthResult.OtpRequired -> {
                    errorMessage = result.message
                }
                is AuthResult.Success -> {
                    pendingPassword = null
                    signedIn = true
                }
                is AuthResult.OtpSent -> {
                    successMessage = result.message
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /**
     * Kirim ulang kode OTP.
     */
    fun resendOtp(email: String, captchaToken: String) {
        launchRequest {
            when (val result = repository.resendOtp(email, captchaToken)) {
                is AuthResult.OtpRequired -> {
                    pendingEmail = result.email
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.OtpSent -> {
                    successMessage = result.message
                }
                is AuthResult.Success -> {
                    signedIn = true
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /**
     * Login dengan akun Google.
     */
    fun signInWithGoogle() {
        launchRequest {
            when (val result = repository.signInWithGoogle()) {
                is AuthResult.OtpRequired -> {
                    pendingEmail = result.email
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.Success -> {
                    signedIn = true
                }
                is AuthResult.OtpSent -> {
                    successMessage = result.message
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /**
     * Login dengan akun Google dari account chooser.
     */
    fun signInWithGoogleAccount(
        email: String,
        name: String? = null,
        idToken: String? = null,
        photoUrl: String? = null,
        captchaToken: String
    ) {
        launchRequest {
            when (val result = repository.signInWithGoogleAccount(email, name, idToken, photoUrl, captchaToken)) {
                is AuthResult.OtpRequired -> {
                    pendingEmail = result.email
                    successMessage = result.message
                    otpRequested = true
                }
                is AuthResult.Success -> {
                    signedIn = true
                }
                is AuthResult.OtpSent -> {
                    successMessage = result.message
                }
                is AuthResult.Failure -> {
                    errorMessage = result.message
                }
            }
        }
    }

    /** Menghapus sesi login. */
    fun logout() {
        repository.logout()
        pendingEmail = null
        pendingName = null
        signedIn = false
        otpRequested = false
    }

    /** Menandai event navigasi ke halaman OTP sudah ditangani. */
    fun consumeOtpRequested() {
        otpRequested = false
    }

    /** Menandai event navigasi ke Home sudah ditangani. */
    fun consumeSignedIn() {
        signedIn = false
    }

    /** Menghapus pesan error (mis. saat user mulai mengetik ulang). */
    fun clearError() {
        errorMessage = null
    }

    /**
     * Menandai pesan sukses sudah ditampilkan.
     *
     * Pada mode debug pesan ini juga memuat kode OTP, sehingga halaman
     * verifikasi bisa menampilkannya saat email tidak bisa dikirim.
     */
    fun consumeSuccessMessage() {
        successMessage = null
    }

    // ========== HELPER ==========

    /**
     * Menjalankan proses autentikasi dengan loading state + error handling.
     */
    private fun launchRequest(block: suspend () -> Unit) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                block()
            } catch (e: Exception) {
                errorMessage = e.message ?: "Something went wrong. Please try again."
            } finally {
                isLoading = false
            }
        }
    }

    /**
     * Data pengguna yang sedang login (null bila belum login).
     */
    fun currentUser(): AuthUser? = repository.currentUser()
}
