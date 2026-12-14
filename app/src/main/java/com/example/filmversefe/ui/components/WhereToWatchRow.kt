package com.example.filmversefe.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.config.ProviderLinks
import com.example.filmversefe.data.model.AvailabilityProvider
import com.example.filmversefe.data.model.FilmAvailability
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils

/**
 * Baris "Where to Watch" pada detail screen.
 *
 * - Baris penuh dengan garis pemisah tipis di atas & bawah
 * - Kiri: teks "Where to Watch"
 * - Kanan: logo provider (maks. 3) lalu chevron
 * - Saat data dimuat: skeleton kecil; saat data kosong: hanya chevron
 */
@Composable
fun WhereToWatchRow(
    availability: FilmAvailability?,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Where to Watch",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite,
                modifier = Modifier.weight(1f)
            )

            if (isLoading) {
                ProviderLogoSkeleton()
            } else {
                availability?.topProviders.orEmpty().forEach { provider ->
                    ProviderLogo(
                        provider = provider,
                        size = 28.dp,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Lihat ketersediaan",
                tint = FilmverseLightGray,
                modifier = Modifier.size(22.dp)
            )
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )
    }
}

/**
 * Logo provider (rounded).
 *
 * Bila TMDB tidak menyediakan logo, ditampilkan inisial nama provider.
 */
@Composable
fun ProviderLogo(
    provider: AvailabilityProvider,
    size: Dp,
    modifier: Modifier = Modifier
) {
    ProviderLogo(
        name = provider.name,
        logoPath = provider.logoPath,
        size = size,
        modifier = modifier,
        providerId = if (provider.tmdbProviderId > 0) provider.tmdbProviderId else null
    )
}

@Composable
fun ProviderLogo(
    name: String,
    logoPath: String?,
    size: Dp,
    modifier: Modifier = Modifier,
    providerId: Int? = null
) {
    // 1. Prioritaskan kecocokan nama (termasuk bioskop XXI, CGV, Cinépolis, atau layanan streaming)
    val localUrl = ProviderLinks.localLogoForName(name)
        ?: (if (providerId != null) ProviderLinks.localLogoForId(providerId) else null)

    val resolvedUrl: String? = localUrl ?: logoPath
    val logoModel = ImageLoaderUtils.getProviderLogoModel(resolvedUrl)
    val fallbackModel = if (resolvedUrl != logoPath && !logoPath.isNullOrBlank()) {
        ImageLoaderUtils.getProviderLogoModel(logoPath)
    } else null

    var isError by remember(resolvedUrl) { mutableStateOf(false) }

    // Tanpa border atau chip background sesuai instruksi desain
    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        val displayModel = if (isError) fallbackModel else logoModel
        if (displayModel != null) {
            AsyncImage(
                model = displayModel,
                contentDescription = name,
                contentScale = ContentScale.Fit,
                onError = {
                    if (!isError) isError = true
                },
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = name.take(1).uppercase(),
                fontSize = (size.value / 2.2f).sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite.copy(alpha = 0.8f)
            )
        }
    }
}

/**
 * Skeleton kecil untuk area logo selagi dataDimuat.
 */
@Composable
fun ProviderLogoSkeleton(
    modifier: Modifier = Modifier,
    size: Dp = 28.dp
) {
    val transition = rememberInfiniteTransition(label = "provider_logo_skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 700),
            repeatMode = RepeatMode.Reverse
        ),
        label = "provider_logo_skeleton_alpha"
    )

    Box(
        modifier = modifier
            .padding(start = 6.dp)
            .size(size)
            .clip(RoundedCornerShape(size / 3))
            .background(Color.White.copy(alpha = alpha * 0.2f))
    )
}

/**
 * Baris "Buy Tickets" pada detail screen untuk film NOW_PLAYING.
 *
 * Desain identik [WhereToWatchRow] dengan 3 logo jaringan bioskop di dekat ikon >.
 * Menggunakan BottomSheet untuk memilih jaringan bioskop.
 */
@Composable
fun BuyTicketsRow(
    providers: List<AvailabilityProvider> = emptyList(),
    isLoading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayProviders = if (providers.any { it.isCinema }) {
        providers.filter { it.isCinema }.take(3)
    } else {
        ProviderLinks.CINEMAS.take(3).map { cinema ->
            AvailabilityProvider(
                key = cinema.id,
                name = cinema.name,
                logoPath = cinema.logoUrl,
                isCinema = true
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .heightIn(min = 56.dp)
                .padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Buy Tickets",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite,
                modifier = Modifier.weight(1f)
            )

            if (isLoading) {
                ProviderLogoSkeleton()
            } else {
                displayProviders.forEach { provider ->
                    ProviderLogo(
                        provider = provider,
                        size = 28.dp,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Buy tickets",
                tint = FilmverseLightGray,
                modifier = Modifier.size(22.dp)
            )
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )
    }
}
