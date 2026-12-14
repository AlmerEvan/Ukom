package com.example.filmversefe.ui.utils

import android.content.Context
import com.example.filmversefe.R
import com.example.filmversefe.data.api.RetrofitClient

/**
 * Utility untuk custom image loading dengan Coil
 * Support untuk drawable resources dengan "drawable://" prefix dan URL lokal/TMDB
 */
object ImageLoaderUtils {

    /**
     * Normalisasi URL lokal (127.0.0.1, localhost, path relatif) ke host RetrofitClient aktif
     */
    fun normalizeUrl(url: String?): String? {
        if (url.isNullOrBlank()) return null
        val trimmed = url.trim()

        val baseHost = RetrofitClient.baseUrl.substringBefore("/api").trimEnd('/')

        return when {
            trimmed.contains("/storage/") && !trimmed.startsWith("https://") -> {
                val pathAfterStorage = trimmed.substringAfter("/storage/")
                "$baseHost/storage/$pathAfterStorage"
            }
            trimmed.startsWith("http://127.0.0.1:8000") -> {
                "$baseHost${trimmed.removePrefix("http://127.0.0.1:8000")}"
            }
            trimmed.startsWith("http://localhost:8000") -> {
                "$baseHost${trimmed.removePrefix("http://localhost:8000")}"
            }
            trimmed.startsWith("http://10.0.2.2:8000") && !baseHost.contains("10.0.2.2") -> {
                "$baseHost${trimmed.removePrefix("http://10.0.2.2:8000")}"
            }
            // Path relatif tanpa garis miring awal (mis. "storage/uploads/posters/x.jpg")
            trimmed.startsWith("storage/") -> {
                "$baseHost/$trimmed"
            }
            trimmed.startsWith("/") -> {
                "$baseHost$trimmed"
            }
            else -> trimmed
        }
    }

    /**
     * Konversi posterUrl ke model yang bisa digunakan AsyncImage
     * Format: "drawable://R.drawable.xxx" atau "banner_name" atau URL biasa
     *
     * Untuk drawable lokal dikembalikan sebagai URI `android.resource://`
     * karena Coil 2 hanya menerima String/Uri/Drawable/Bitmap/ByteArray -
     * resource id (Int) tidak bisa dimuat dan akan menghasilkan gambar kosong.
     */
    fun getImageModel(
        context: Context,
        posterUrl: String?
    ): Any? {
        if (posterUrl.isNullOrBlank()) return null
        val normalized = normalizeUrl(posterUrl) ?: return null

        return when {
            normalized.startsWith("drawable://") -> {
                // Extract resource ID dari drawable path
                val resourceName = normalized.removePrefix("drawable://")
                resourceUri(context, resourceName)
            }
            normalized.startsWith("http://") || normalized.startsWith("https://") -> {
                // URL biasa dari internet atau LAN
                normalized
            }
            else -> {
                // Assume it's a drawable resource name (e.g., "banner_inception")
                resourceUri(context, normalized)
            }
        }
    }

    /**
     * URI resource lokal untuk drawable yangNamanya.
     *
     * Mengembalikan null bila resource tidak ditemukan, supaya UI bisa
     * menampilkan placeholder alih-alih gambar rusak.
     */
    private fun resourceUri(context: Context, resourceName: String): String? {
        val resourceId = context.resources.getIdentifier(
            resourceName,
            "drawable",
            context.packageName
        )
        if (resourceId == 0) return null
        return "android.resource://${context.packageName}/$resourceId"
    }

    /**
     * URL thumbnail poster (WebP 300x450) bila tersedia.
     *
     * Hanya berlaku untuk poster lokal yang tersimpan di
     * \`/storage/uploads/posters/\`. File thumbnail dihasilkan oleh
     * \`php tools/gen_thumbs.php\` dan tidak mengubah file asli.
     * Mengembalikan null bila URL tidak punya versi thumbnail,
     * sehingga pemanggil bisa memakai poster asli sebagai cadangan.
     */
    fun thumbUrl(posterUrl: String?): String? {
        val full = normalizeUrl(posterUrl) ?: return null
        if (full.contains("/thumbs/")) return full
        if (!full.contains("/storage/uploads/posters/")) return null

        val base = full.substringBefore('?')
        val ext = base.substringAfterLast('.', "")
        if (ext.isEmpty()) return null

        return base.removeSuffix("." + ext).replace(
            "/storage/uploads/posters/",
            "/storage/uploads/posters/thumbs/"
        ) + ".webp"
    }

    /**
     * Model gambar poster versi thumbnail (jauh lebih ringan).
     * Kembalikan [getImageModel] bila thumbnail tidak tersedia.
     */
    fun getPosterThumbModel(context: Context, posterUrl: String?): Any? {
        val thumb = thumbUrl(posterUrl)
        return thumb ?: getImageModel(context, posterUrl)
    }

    /**
     * Model gambar untuk backdrop film (rasio 16:9).
     *
     * - URL TMDB (`/t/p/<size>/<file>`) dinormalkan ke ukuran `w1280`:
     *   tajam untuk backdrop selebar layar, namun tetap ringan.
     * - URL biasa & drawable lokal diproses seperti [getImageModel].
     */
    fun getBackdropImageModel(
        context: Context,
        backdropUrl: String?
    ): Any? {
        if (backdropUrl.isNullOrBlank()) return null
        val normalized = normalizeUrl(backdropUrl) ?: return null

        if (normalized.startsWith("http://") || normalized.startsWith("https://")) {
            if (normalized.contains("image.tmdb.org")) {
                return TMDB_SIZE_PATTERN.replace(normalized, "/t/p/$TMDB_BACKDROP_SIZE/")
            }
            return normalized
        }
        return getImageModel(context, normalized)
    }

    /** Ukuran backdrop TMDB yang dipakai untuk tampilan 16:9. */
    private const val TMDB_BACKDROP_SIZE = "w1280"

    /** Pola ukuran gambar TMDB, contoh: `/t/p/w1280/`. */
    private val TMDB_SIZE_PATTERN = Regex("/t/p/[a-zA-Z0-9]+/")

    /**
     * Model gambar logo provider (watch provider) dari TMDB.
     *
     * [logoPath] adalah path relatif dari TMDB (contoh: "/abc123.jpg").
     * Mengembalikan null bila path kosong supaya UI bisa menampilkan
     * inisial nama provider sebagai fallback.
     */
    fun getProviderLogoModel(
        logoPath: String?,
        size: String = "w92"
    ): Any? {
        if (logoPath.isNullOrBlank()) return null
        if (logoPath.startsWith("http://") || logoPath.startsWith("https://")) return logoPath
        if (logoPath.startsWith("/storage") || logoPath.startsWith("storage/")) {
            val base = com.example.filmversefe.data.api.RetrofitClient.baseUrl.replace(Regex("/api/?$"), "")
            val path = if (logoPath.startsWith("/")) logoPath else "/$logoPath"
            return "$base$path"
        }
        return "https://image.tmdb.org/t/p/$size$logoPath"
    }
}
