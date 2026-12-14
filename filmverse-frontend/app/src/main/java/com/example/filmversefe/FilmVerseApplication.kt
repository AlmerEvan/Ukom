package com.example.filmversefe

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences

/**
 * FILMVERSE Application
 *
 * Selain menyiapkan token API, class ini juga menjadi pemilik tunggal
 * ImageLoader Coil supaya semua gambar memakai:
 * - cache memori 25% RAM (gambar yang sama tidak diunduh ulang),
 * - cache disk 64 MB (poster tetap muncul saat pindah layar / offline ringan),
 * - tanpa animasi fade agar poster langsung tampil.
 */
class FilmVerseApplication : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        val prefs = UserPreferences(this)
        RetrofitClient.tokenProvider = { prefs.authToken }
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .crossfade(false)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(cacheDir.resolve("image_cache"))
                    .maxSizeBytes(64L * 1024 * 1024)
                    .build()
            }
            .build()
    }
}
