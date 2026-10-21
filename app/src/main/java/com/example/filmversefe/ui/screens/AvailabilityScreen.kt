package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.config.AvailabilityMapper
import com.example.filmversefe.data.config.ProviderLinks
import com.example.filmversefe.data.model.AvailabilityProvider
import com.example.filmversefe.data.model.FilmAvailability
import com.example.filmversefe.ui.components.ProviderLogo
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ExternalLinkLauncher
import com.example.filmversefe.ui.viewmodel.DetailViewModel
import kotlinx.coroutines.launch

/**
 * Screen "Availability" - daftar tempat menonton film.
 *
 * Berisi section per jenis ketersediaan (In Cinemas, Stream, Rent, Buy)
 * dengan baris provider: logo + nama di kiri, nama negara/region di kanan,
 * lalu chevron.
 *
 * Tanpa atribusi pihak ketiga dan tanpa elemen upgrade/pengaturan store.
 */
@Composable
fun AvailabilityScreen(
    viewModel: DetailViewModel,
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val film = viewModel.film
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val availability: FilmAvailability? = remember(film) {
        film?.let { AvailabilityMapper.build(it) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // ===== APP BAR =====
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }

                Spacer(modifier = Modifier.size(4.dp))

                Text(
                    text = "Availability",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite
                )
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.4f),
                thickness = 0.5.dp
            )

            // ===== CONTENT =====
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = FilmverseCrimsonRed,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                errorMessage != null -> {
                    AvailabilityEmptyState(errorMessage)
                }

                availability == null || availability.isEmpty -> {
                    AvailabilityEmptyState("Belum ada informasi tempat menonton")
                }

                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        availability.sections.forEach { section ->
                            item(key = "label_${section.type}") {
                                Text(
                                    text = section.title,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = FilmverseLightGray.copy(alpha = 0.65f),
                                    modifier = Modifier.padding(
                                        start = 24.dp,
                                        end = 24.dp,
                                        top = 24.dp,
                                        bottom = 8.dp
                                    )
                                )
                            }

                            items(
                                items = section.providers,
                                key = { "${section.type}_${it.key}" }
                            ) { provider ->
                                AvailabilityProviderRow(
                                    provider = provider,
                                    onClick = {
                                        val url = urlFor(provider, film?.title.orEmpty())
                                        val opened = ExternalLinkLauncher.open(context, url)
                                        if (!opened) {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Tidak dapat membuka tautan provider"
                                                )
                                            }
                                        }
                                    }
                                )

                                HorizontalDivider(
                                    color = FilmverseBorder.copy(alpha = 0.35f),
                                    thickness = 0.5.dp
                                )
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }
}

/**
 * Baris provider: logo + nama (kiri), negara/region (kanan), chevron.
 */
@Composable
private fun AvailabilityProviderRow(
    provider: AvailabilityProvider,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ProviderLogo(provider = provider, size = 32.dp)

        Text(
            text = provider.name,
            style = MaterialTheme.typography.titleMedium,
            color = FilmverseOffWhite,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        if (provider.region.isNotBlank()) {
            Text(
                text = provider.region,
                fontSize = 13.sp,
                color = FilmverseLightGray.copy(alpha = 0.85f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = FilmverseLightGray,
            modifier = Modifier.size(20.dp)
        )
    }
}

/**
 * Empty state untuk screen availability.
 */
@Composable
private fun AvailabilityEmptyState(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            color = FilmverseLightGray.copy(alpha = 0.8f),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}

/**
 * URL resmi provider.
 *
 * - Bioskop -> beranda jaringan bioskop
 * - Streaming -> pencarian judul di situs provider
 * - Tanpa pemetaan -> fallback pencarian web (judul + nama provider)
 */
private fun urlFor(provider: AvailabilityProvider, title: String): String {
    return if (provider.isCinema) {
        ProviderLinks.cinemaUrl(provider.key)
            ?: ProviderLinks.webSearchUrl(title, provider.name)
    } else {
        ProviderLinks.streamingUrl(provider.tmdbProviderId, provider.name, title)
    }
}
