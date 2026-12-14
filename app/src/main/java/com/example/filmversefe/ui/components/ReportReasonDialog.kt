package com.example.filmversefe.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.launch

/**
 * Dialog daftar alasan pelaporan yang bisa dipakai ulang (review, list, komentar).
 *
 * Tampilan, ukuran kartu dan gaya tiap pilihan disamakan persis dengan popup
 * "Report account" ([SocialReportDialog]) agar pengalaman melapor konsisten.
 * [title] hanya dipakai untuk keperluan aksesibilitas/pemanggil, tidak
 * ditampilkan sebagai header.
 *
 * [onSubmit] mengirim alasan terpilih dan mengembalikan pesan hasil dari server;
 * dialog menampilkan Toast lalu menutup diri.
 */
@Composable
fun ReportReasonDialog(
    title: String,
    reasons: List<String>,
    onDismiss: () -> Unit,
    onSubmit: suspend (reason: String) -> Result<String>
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isSubmitting by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { if (!isSubmitting) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.93f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF222934),
            tonalElevation = 0.dp
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(reasons) { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = !isSubmitting) {
                                isSubmitting = true
                                scope.launch {
                                    onSubmit(reason)
                                        .onSuccess { message ->
                                            android.widget.Toast.makeText(
                                                context,
                                                message,
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                        .onFailure { e ->
                                            android.widget.Toast.makeText(
                                                context,
                                                e.message ?: "Could not send report.",
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    isSubmitting = false
                                    onDismiss()
                                }
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                                .border(
                                    width = 2.dp,
                                    color = Color(0xFF5E6D82),
                                    shape = CircleShape
                                )
                        )

                        Text(
                            text = reason,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF8FA3B8),
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
