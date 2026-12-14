package com.example.filmversefe.data.repository

import android.content.Context

/**
 * Provider tunggal untuk [AuthRepository].
 *
 * Dipakai agar seluruh layar autentikasi memakai instance repository yang sama
 * (dummy account yang berhasil didaftarkan tidak hilang saat pindah layar).
 *
 * TODO: ganti `FakeAuthRepository` dengan repository backend asli di sini saja,
 *       seluruh UI tidak perlu diubah.
 */
object AuthRepositoryProvider {

    @Volatile
    private var instance: AuthRepository? = null

    /**
     * Mengambil instance [AuthRepository] (lazy & singleton).
     */
    fun get(context: Context): AuthRepository {
        return instance ?: synchronized(this) {
            instance ?: RemoteAuthRepository(context.applicationContext).also { instance = it }
        }
    }
}
