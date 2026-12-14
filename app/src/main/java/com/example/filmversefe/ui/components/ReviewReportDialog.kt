package com.example.filmversefe.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.example.filmversefe.data.repository.AccountRepository

/**
 * Dialog alasan pelaporan review.
 *
 * Isi & gaya dialog diambil dari [ReportReasonDialog] (sama dengan popup
 * report akun) supaya pengalaman melapor konsisten di seluruh aplikasi.
 */
@Composable
fun ReviewReportDialog(
    reviewId: Int,
    onDismiss: () -> Unit
) {
    val repository = remember { AccountRepository() }

    val reasons = remember {
        listOf(
            "Review contains abusive, aggressive or harassing language",
            "Review contains racist, sexist, homophobic or other discriminatory views",
            "Review contains spoilers without warning",
            "Review is spam or advertising",
            "Review is plagiarism of another member's review",
            "Review is off-topic or not about the film",
            "Other"
        )
    }

    ReportReasonDialog(
        title = "Report review",
        reasons = reasons,
        onDismiss = onDismiss,
        onSubmit = { reason -> repository.reportReview(reviewId, reason) }
    )
}
