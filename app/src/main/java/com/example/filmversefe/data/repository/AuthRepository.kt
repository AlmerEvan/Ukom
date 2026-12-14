package com.example.filmversefe.data.repository

import com.example.filmversefe.data.model.AuthUser

/**
 * Hasil dari sebuah proses autentikasi.
 *
 * Dipakai agar UI bisa membedakan:
 * - perlu lanjut ke halaman verifikasi OTP ([OtpSent])
 * - sesi berhasil dibuat ([Success])
 * - terjadi kesalahan yang harus ditampilkan ke user ([Failure])
 */
sealed class AuthResult {

    /** Kode OTP berhasil dibuat dan dikirim ke [email]. */
    data class OtpSent(
        val email: String,
        val message: String
    ) : AuthResult()

    /**
     * Password benar tetapi login berasal dari perangkat baru / perangkat yang
     * sudah lama tidak dipakai, sehingga perlu kode OTP.
     */
    data class OtpRequired(
        val email: String,
        val message: String
    ) : AuthResult()

    /** Autentikasi berhasil, pengguna sudah memiliki sesi aktif. */
    data class Success(
        val user: AuthUser
    ) : AuthResult()

    /** Autentikasi gagal, [message] berisi pesan yang ditampilkan ke user. */
    data class Failure(
        val message: String
    ) : AuthResult()
}

/**
 * Kontrak repository untuk seluruh fitur autentikasi FILMVERSE.
 *
 * Saat ini hanya ada implementasi dummy ([FakeAuthRepository]) karena backend
 * belum tersedia. Semua layar autentikasi hanya bergantung pada interface ini,
 * sehingga implementasi dapat diganti ke backend asli tanpa mengubah UI.
 *
 * TODO: ganti implementasi dengan repository yang memanggil API backend.
 */
/**
 * Hasil dari alur lupa password: minta OTP -> verifikasi kode -> password baru.
 */
sealed class PasswordResetResult {

    /** Kode OTP berhasil dibuat dan dikirim ke [email]. */
    data class OtpSent(val email: String, val message: String) : PasswordResetResult()

    /** Kode OTP valid; [resetToken] dipakai untuk mengganti password. */
    data class Verified(val resetToken: String, val message: String) : PasswordResetResult()

    /** Password berhasil diganti. */
    data class Completed(val message: String) : PasswordResetResult()

    /** Terjadi kesalahan; [message] ditampilkan ke pengguna. */
    data class Failure(val message: String) : PasswordResetResult()
}

interface AuthRepository {

    val requiresCaptcha: Boolean
        get() = true

    /**
     * Login memakai email dan password tanpa OTP.
     *
     * @param email Email pengguna
     * @param password Password pengguna
     * @return [AuthResult.Success] bila sesi berhasil dibuat
     */
    suspend fun loginWithEmail(email: String, password: String? = null, captchaToken: String): AuthResult

    /**
     * Mendaftarkan akun baru (nama + email + password) dan meminta OTP.
     *
     * @param name Nama pengguna
     * @param email Email yang akan didaftarkan
     * @param password Password akun baru
     * @return [AuthResult.Failure] bila email sudah terdaftar
     */
    suspend fun registerWithOtp(
        name: String,
        email: String,
        password: String? = null,
        captchaToken: String
    ): AuthResult

    /**
     * Memverifikasi kode OTP (dipakai pada alur registrasi).
     *
     * @param email Email tujuan OTP
     * @param code Kode OTP yang dimasukkan user (6 digit)
     * @param name Nama pengguna bila proses ini adalah registrasi
     * @param password Password akun baru
     * @return [AuthResult.Success] bila kode valid
     */
    suspend fun verifyOtp(email: String, code: String, name: String?, password: String? = null): AuthResult

    /**
     * Login memakai akun Google.
     *
     * @return [AuthResult.Success] bila login berhasil
     */
    suspend fun signInWithGoogle(): AuthResult

    /**
     * Login dengan akun Google yang dipilih dari Google Account Chooser.
     */
    suspend fun signInWithGoogleAccount(
        email: String,
        name: String? = null,
        idToken: String? = null,
        photoUrl: String? = null,
        captchaToken: String
    ): AuthResult = signInWithGoogle()

    /**
     * Mengirim ulang kode OTP.
     *
     * @param email Email tujuan OTP
     * @return [AuthResult.OtpSent] bila kode baru berhasil dibuat
     */
    suspend fun resendOtp(email: String, captchaToken: String): AuthResult

    /**
     * Mendaftarkan akun cinema owner baru dan mengajukan bioskop.
     */
    suspend fun registerCinemaOwner(request: com.example.filmversefe.data.api.RegisterCinemaOwnerRequest): AuthResult

    /**
     * Memeriksa status persetujuan pengajuan bioskop terkini via auth/me.
     */
    suspend fun checkApplicationStatus(): AuthResult

    /**
     * Cek apakah email tersebut sudah pernah didaftarkan.
     */
    fun isEmailRegistered(email: String): Boolean

    /**
     * Sesi aktif saat ini, atau `null` bila belum login.
     */
    fun currentUser(): AuthUser?

    /**
     * Status login saat ini.
     */
    fun isLoggedIn(): Boolean

    /**
     * Meminta kode OTP reset password untuk email terdaftar.
     */
    suspend fun requestPasswordReset(email: String): PasswordResetResult

    /**
     * Memverifikasi kode OTP reset password dan mendapatkan reset token.
     */
    suspend fun verifyPasswordResetOtp(email: String, code: String): PasswordResetResult

    /**
     * Mengganti password memakai reset token hasil verifikasi OTP.
     */
    suspend fun resetPassword(email: String, resetToken: String, newPassword: String): PasswordResetResult

    /**
     * Menghapus sesi login.
     */
    fun logout()
}
