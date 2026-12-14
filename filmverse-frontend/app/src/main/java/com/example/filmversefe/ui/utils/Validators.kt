package com.example.filmversefe.ui.utils

import android.util.Patterns

/**
 * Helper validasi input untuk form autentikasi.
 */
object Validators {

    /** Panjang minimal password yang dipakai seluruh form. */
    const val MIN_PASSWORD_LENGTH = 6

    /** Nama orang: hanya huruf dan spasi (tanpa angka, simbol, atau emoji). */
    private val PERSON_NAME_PATTERN = Regex("^[\\p{L}][\\p{L} ]*$")

    /**
     * Mengecek apakah [email] memiliki format email yang valid.
     */
    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return false
        return Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
    }

    /**
     * Nama hanya boleh berisi huruf dan spasi.
     * Angka, simbol, dan emoji membuat nama dianggap tidak valid.
     */
    fun isValidPersonName(name: String): Boolean {
        val trimmed = name.trim()
        if (trimmed.length < 2) return false
        return PERSON_NAME_PATTERN.matches(trimmed)
    }

    /** Password: minimal 6 karakter serta gabungan huruf, angka, dan simbol. */
    fun isStrongPassword(password: String): Boolean = passwordProblem(password) == null

    /** Alasan nama ditolak, atau `null` bila valid. */
    fun nameProblem(name: String): String? {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> "Name cannot be empty"
            trimmed.length < 2 -> "Name must be at least 2 characters"
            !PERSON_NAME_PATTERN.matches(trimmed) ->
                "Name cannot contain numbers, symbols or emoji"
            else -> null
        }
    }

    /** Alasan email ditolak, atau `null` bila valid. */
    fun emailProblem(email: String): String? {
        val trimmed = email.trim()
        return when {
            trimmed.isEmpty() -> "Email cannot be empty"
            !isValidEmail(trimmed) -> "Invalid email format"
            else -> null
        }
    }

    /** Alasan password ditolak, atau `null` bila valid. */
    fun passwordProblem(password: String): String? = when {
        password.isEmpty() -> "Password cannot be empty"
        password.length < MIN_PASSWORD_LENGTH ->
            "Password must be at least $MIN_PASSWORD_LENGTH characters"
        password.none { it.isLetter() } ->
            "Password must contain at least one letter"
        password.none { it.isDigit() } ->
            "Password must contain at least one number"
        password.none { !it.isLetterOrDigit() } ->
            "Password must contain at least one symbol"
        else -> null
    }
}
