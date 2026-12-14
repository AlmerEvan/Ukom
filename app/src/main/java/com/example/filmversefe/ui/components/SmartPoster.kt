package com.example.filmversefe.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import com.example.filmversefe.ui.utils.ImageLoaderUtils

/**
 * Poster film yang otomatis memakai thumbnail WebP (300x450) bila ada.
 *
 * - Menghemat bandwidth: 1 poster bisa turun dari ~1.3 MB ke ~23 KB.
 * - Bila thumbnail tidak tersedia/gagal dimuat, otomatis mundur ke
 *   poster asli sehingga tidak pernah muncul gambar kosong.
 * - Hanya untuk poster berukuran kecil (grid, list, strip). Untuk
 *   hero/backdrop maupun layar detail tetap pakai [AsyncImage] biasa
 *   agar tetap tajam.
 */
@Composable
fun SmartPoster(
    posterUrl: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center
) {
    val context = LocalContext.current

    val fullModel = remember(posterUrl) {
        ImageLoaderUtils.getImageModel(context, posterUrl)
    }
    val thumbModel = remember(posterUrl) {
        ImageLoaderUtils.getPosterThumbModel(context, posterUrl)
    }

    var model by remember(posterUrl) { mutableStateOf(thumbModel) }

    AsyncImage(
        model = model,
        contentDescription = contentDescription,
        contentScale = contentScale,
        alignment = alignment,
        modifier = modifier,
        onState = { state ->
            if (state is AsyncImagePainter.State.Error && model != fullModel) {
                // Thumbnail hilang/rusak -> pakai poster asli.
                model = fullModel
            }
        }
    )
}
