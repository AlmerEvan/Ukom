package com.example.filmversefe.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray

/**
 * Komponen Error State standar FILMVERSE.
 *
 * Mengikuti desain "No Review" pada Viewer Review di Movie Detail Screen:
 * - Tidak ada emoji warning, tanda silang merah, atau icon ilustrasi besar di tengah.
 * - Teks minimalis, elegan, terpusat, dengan headlineMedium font weight Light.
 * - Tombol aksi (Try Again / Go Back) mengadopsi pendekatan minimalis tombol "Remind Me"
 *   (tanpa border merah, tanpa background mencolok, perpaduan icon proporsional + teks).
 */
@Composable
fun FilmverseErrorState(
    message: String,
    modifier: Modifier = Modifier,
    onRetry: (() -> Unit)? = null,
    retryText: String = "Try Again",
    onBack: (() -> Unit)? = null,
    backText: String = "Go Back"
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Teks error: style identik dengan "No Review" di Movie Detail
            Text(
                text = message,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            // Tombol aksi minimalis bergaya "Remind Me"
            if (onRetry != null || onBack != null) {
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onBack != null) {
                        // Tombol Sekunder: Go Back
                        Row(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onBack
                                )
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = backText,
                                tint = FilmverseLightGray,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = backText,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = 0.2.sp,
                                    color = FilmverseLightGray
                                )
                            )
                        }
                    }

                    if (onRetry != null) {
                        // Tombol Utama: Try Again (sedikit lebih besar, icon + teks warna merah)
                        Row(
                            modifier = Modifier
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onRetry
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = retryText,
                                tint = FilmverseCrimsonRed,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = retryText,
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontSize = 15.sp,
                                    lineHeight = 20.sp,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = 0.2.sp,
                                    color = FilmverseCrimsonRed
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
