package com.example.filmversefe.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.components.FilmverseStarRatingPicker
import com.example.filmversefe.ui.viewmodel.AddReviewViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// ==========================================
// Palette mengikuti mockup "Log The Hunger Games"
// ==========================================
private val LogBg = Color(0xFF14181C)
private val LogBorder = Color(0xFF202830)
private val LogTitle = Color(0xFFE1E7ED)
private val LogLabel = Color(0xFF6B7B8C)
private val LogValue = Color(0xFF8FA0B0)
private val LogReviewText = Color(0xFFCAD4DE)
private val LogPlaceholder = Color(0xFF5C6975)

private val LogButtonRed = Color(0xFFE50914)
private val LogButtonRedPressed = Color(0xFFC10710)

/**
 * Screen tambah / ubah review film.
 *
 * Layout mengikuti mockup log film:
 * - Top bar rapi: tombol back (kiri), judul di tengah, tombol hapus tanpa teks (kanan, mode edit)
 * - Judul film tanpa poster
 * - Baris tanggal (tanpa tombol silang), memakai tanggal hari ini
 * - Baris rating bintang yang sama dengan pop-up aksi di Movie Detail
 * - Kolom teks review tanpa border
 * - Tombol "Post" di bawah layar, gaya sama dengan tombol Sign In
 */
@Composable
fun AddReviewScreen(
    filmId: String,
    filmTitle: String,
    viewModel: AddReviewViewModel,
    onBackClick: () -> Unit = {},
    onSubmitted: () -> Unit = {}
) {
    val context = LocalContext.current
    val rating = viewModel.rating
    val reviewText = viewModel.reviewText
    val isEditMode = viewModel.isEditMode
    val isSubmitting = viewModel.isSubmitting
    val canSubmit = viewModel.canSubmit

    var showDeleteDialog by remember { mutableStateOf(false) }

    // Tanggal hari ini, format sama seperti mockup (English)
    val today = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))
    }

    LaunchedEffect(filmId) {
        viewModel.load(filmId)
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearError()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LogBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // ==========================================
        // Top bar: back (kiri) - judul (tengah) - hapus tanpa teks (kanan)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = LogTitle,
                    modifier = Modifier.size(22.dp)
                )
            }

            Text(
                text = if (isEditMode) "Edit Review" else "Add Review",
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = LogTitle,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth()
                    .padding(horizontal = 56.dp)
            )

            if (isEditMode) {
                IconButton(
                    onClick = { showDeleteDialog = true },
                    enabled = !isSubmitting && !viewModel.isDeleting,
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete review",
                        tint = LogTitle,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        HorizontalDivider(color = LogBorder, thickness = 1.dp)

        // ==========================================
        // Judul film (tanpa poster)
        // ==========================================
        Text(
            text = filmTitle,
            fontSize = 19.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = LogTitle,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )

        HorizontalDivider(color = LogBorder, thickness = 1.dp)

        // ==========================================
        // Baris tanggal (tanpa tombol silang)
        // ==========================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Date",
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal,
                color = LogLabel
            )

            Text(
                text = today,
                fontSize = 15.sp,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Normal,
                color = LogValue,
                textAlign = TextAlign.End
            )
        }

        HorizontalDivider(color = LogBorder, thickness = 1.dp)

        // ==========================================
        // Baris rating: 5 bintang (sama dengan pop-up di Movie Detail) + label "Rate"
        // ==========================================
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 16.dp)
        ) {
            FilmverseStarRatingPicker(
                rating = rating,
                onRatingChanged = { viewModel.updateRating(it) }
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Rate",
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Normal,
                color = LogLabel
            )
        }

        HorizontalDivider(color = LogBorder, thickness = 1.dp)

        // ==========================================
        // Kolom review (tanpa border)
        // ==========================================
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            BasicTextField(
                value = reviewText,
                onValueChange = { if (it.length <= 2000) viewModel.updateText(it) },
                modifier = Modifier.fillMaxSize(),
                textStyle = TextStyle(
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = LogReviewText
                ),
                cursorBrush = SolidColor(LogReviewText),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default)
            )

            if (reviewText.isEmpty()) {
                Text(
                    text = "Add review...",
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = LogPlaceholder
                )
            }
        }

        // ==========================================
        // Tombol Post di bawah (gaya sama dengan tombol Sign In)
        // ==========================================
        val postInteractionSource = remember { MutableInteractionSource() }
        val isPostPressed by postInteractionSource.collectIsPressedAsState()
        val postScale by animateFloatAsState(
            targetValue = if (isPostPressed && !isSubmitting) 0.985f else 1f,
            label = "postButtonScale"
        )
        val postBgColor by animateColorAsState(
            targetValue = when {
                isSubmitting -> LogButtonRed
                !canSubmit -> LogButtonRed.copy(alpha = 0.55f)
                isPostPressed -> LogButtonRedPressed
                else -> LogButtonRed
            },
            label = "postButtonBg"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .height(48.dp)
                .graphicsLayer {
                    scaleX = postScale
                    scaleY = postScale
                }
                .background(color = postBgColor, shape = RoundedCornerShape(16.dp))
                .clickable(
                    interactionSource = postInteractionSource,
                    indication = null,
                    enabled = canSubmit,
                    onClick = { viewModel.submit(filmId) { onSubmitted() } }
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = Color.White,
                        strokeWidth = 2.dp,
                        trackColor = Color.Transparent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = "Post",
                    fontSize = 15.5.sp,
                    lineHeight = 23.25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }

    // Dialog hapus review (mode edit)
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            containerColor = Color(0xFF1A1F2E),
            title = {
                Text(
                    text = "Delete review",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LogTitle
                )
            },
            text = {
                Text(
                    text = "Your review for this film will be removed.",
                    fontSize = 13.sp,
                    color = LogLabel
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(filmId) { onSubmitted() }
                }) {
                    Text("Delete", color = LogButtonRed, fontWeight = FontWeight.SemiBold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel", color = LogLabel)
                }
            }
        )
    }
}
