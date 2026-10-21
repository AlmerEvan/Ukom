package com.example.filmversefe.ui.utils

import android.util.Patterns

/**
 * Helper validasi input untuk form autentikasi.
 */
object Validators {

    /**
     * Mengecek apakah [email] memiliki format email yang valid.
     */
    fun isValidEmail(email: String): Boolean {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return false
        return Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()
    }
}
