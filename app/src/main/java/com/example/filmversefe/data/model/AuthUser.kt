package com.example.filmversefe.data.model

/**
 * Model pengguna yang sedang login di FILMVERSE.
 *
 * Structuranya sengaja dibuat minimal supaya mudah dipetakan ke response
 * backend nanti:
 *
 * TODO: ganti dengan DTO dari backend (mis. `AuthUserDto`) saat repository
 *       asli sudah tersedia.
 *
 * @param id ID unik pengguna
 * @param name Nama tampilan pengguna
 * @param email Email pengguna (dipakai sebagai identitas login)
 */
data class AuthUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String = "user",
    val isActive: Boolean = true,
    val applicationStatus: String? = null,
    val cinemaId: Int? = null,
    val cinemaName: String? = null,
    val rejectionReason: String? = null,
    val accountStatus: String? = null,
    /** Akun Google tidak punya password (null) sampai pengguna membuatnya sendiri. */
    val hasPassword: Boolean = true,
    val provider: String? = null
)
