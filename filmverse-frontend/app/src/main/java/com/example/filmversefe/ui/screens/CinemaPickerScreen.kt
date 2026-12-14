package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.model.ticketing.Cinema
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.ticketing.CinemaPickerViewModel

/**
 * Layar pemilih bioskop untuk jaringan tertentu (providerId).
 *
 * Rute: ticketing/cinemas/{filmId}/{providerId}
 */
@Composable
fun CinemaPickerScreen(
    viewModel: CinemaPickerViewModel,
    filmId: String,
    providerId: Int,
    providerName: String = "Studio Location",
    onBackClick: () -> Unit,
    onCinemaSelected: (cinema: Cinema) -> Unit
) {
    LaunchedEffect(filmId, providerId) {
        viewModel.loadCinemas(filmId, providerId = providerId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // AppBar: "Studio Location" centered, styled like "No Review"
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back", // DIUBAH
                        tint = FilmverseOffWhite
                    )
                }

                Text(
                    text = "Studio Location",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 0.2.sp,
                        color = FilmverseLightGray,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                )
            }

            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )

            when {
                viewModel.isLoading -> CinemaListSkeleton()

                viewModel.errorMessage != null -> FilmverseErrorState(
                    message = viewModel.errorMessage ?: "Failed to load cinemas", // DIUBAH
                    onRetry = { viewModel.loadCinemas(filmId, providerId = providerId) },
                    onBack = onBackClick
                )

                viewModel.cinemas.isEmpty() -> FilmverseErrorState(
                    message = "No cinemas available for this network", // DIUBAH
                    onBack = onBackClick
                )

                else -> LazyColumn {
                    items(viewModel.cinemas) { cinema ->
                        CinemaItem(
                            cinema = cinema,
                            onClick = { onCinemaSelected(cinema) }
                        )
                        HorizontalDivider(
                            color = FilmverseBorder.copy(alpha = 0.3f),
                            thickness = 0.5.dp
                        )
                    }
                    item { Spacer(modifier = Modifier.height(32.dp)) }
                }
            }
        }
    }
}

@Composable
private fun CinemaItem(
    cinema: Cinema,
    onClick: () -> Unit
) {
    val district = extractDistrict(cinema.address, cinema.city)
    val cityLabel = if (district.isNotBlank()) "${cinema.city}, $district" else cinema.city
    val shortAddress = shortenAddress(cinema.address, cinema.city)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .heightIn(min = 64.dp)
            .padding(horizontal = 24.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cinema.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (cityLabel.isNotBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = cityLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = FilmverseLightGray,
                        maxLines = 1
                    )
                }
            }
            if (shortAddress.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = shortAddress,
                    style = MaterialTheme.typography.bodySmall,
                    color = FilmverseLightGray.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = "Select ${cinema.name}", // DIUBAH
            tint = FilmverseLightGray,
            modifier = Modifier.size(20.dp)
        )
    }
}

private fun extractDistrict(address: String, city: String): String {
    val withoutCity = address.removeSuffix(", $city").trim()
    return withoutCity.substringAfterLast(",").trim()
}

private fun shortenAddress(address: String, city: String): String {
    var result = address.removeSuffix(", $city").trim().trimEnd(',').trim()
    val lastPart = result.substringAfterLast(",").trim()
    val hasStreetIndicator = lastPart.contains("No.", ignoreCase = true) ||
                             lastPart.contains("Jl.", ignoreCase = true) ||
                             lastPart.contains("Jalan", ignoreCase = true) ||
                             lastPart.any { it.isDigit() }
    return if (!hasStreetIndicator) {
        result.substringBeforeLast(",").trim()
    } else {
        result
    }
}

@Composable
private fun CinemaListSkeleton() {
    Column {
        repeat(5) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp)
                    .padding(horizontal = 24.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(16.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    ShimmerBox(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .height(12.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }
            }
            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.3f),
                thickness = 0.5.dp
            )
        }
    }
}
