package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.components.AuthErrorMessage
import com.example.filmversefe.ui.components.AuthPrimaryButton
import com.example.filmversefe.ui.components.FilmVerseLogo
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

/**
 * Halaman Verifikasi OTP FILMVERSE.
 *
 * Berisi 6 kotak input angka dengan auto-focus berpindah ke kotak berikutnya,
 * tombol "Verifikasi", timer hitung mundur 60 detik, dan tombol "Kirim ulang kode"
 * yang baru aktif setelah timer habis.
 *
 * Kode OTP dummy yang valid adalah "123456".
 *
 * @param viewModel AuthViewModel untuk proses verifikasi
 * @param email Email tujuan OTP
 * @param name Nama pengguna (hanya diisi untuk alur registrasi)
 * @param onBackClick Callback untuk kembali ke halaman sebelumnya
 */
@Composable
fun OtpVerificationScreen(
    viewModel: AuthViewModel,
    email: String,
    name: String? = null,
    onBackClick: () -> Unit = {}
) {
    var code by remember { mutableStateOf("") }
    var secondsLeft by remember { mutableIntStateOf(RESEND_COUNTDOWN_SECONDS) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    val isLoading = viewModel.isLoading

    // Auto fokus ke input OTP saat halaman dibuka
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Timer hitung mundur untuk kirim ulang kode
    LaunchedEffect(secondsLeft) {
        if (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
    }

    fun submit() {
        if (code.length != OTP_LENGTH) return
        focusManager.clearFocus()
        viewModel.verifyOtp(code, email, name)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Tombol back
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Logo FILMVERSE
            FilmVerseLogo(fontSize = 32.sp)

            Spacer(modifier = Modifier.height(28.dp))

            // Judul & petunjuk
            Text(
                text = "Verify Code",
                style = MaterialTheme.typography.headlineSmall,
                color = FilmverseOffWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Code sent to $email",
                style = MaterialTheme.typography.bodyMedium,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // 6 kotak OTP.
            // Satu BasicTextField transparan dipakai sebagai input agar fokus
            // otomatis berpindah ke kotak berikutnya (serta mendukung paste).
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    repeat(OTP_LENGTH) { index ->
                        val digit = code.getOrNull(index)
                        val isActive = index == code.length

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .background(
                                    color = if (digit != null) {
                                        FilmverseCrimsonRed.copy(alpha = 0.12f)
                                    } else {
                                        Color(0x0DFFFFFF)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .border(
                                    width = 1.dp,
                                    color = when {
                                        digit != null -> FilmverseCrimsonRed
                                        isActive -> FilmverseOffWhite.copy(alpha = 0.6f)
                                        else -> Color(0x14FFFFFF)
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digit?.toString() ?: "",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = FilmverseOffWhite
                            )
                        }
                    }
                }

                BasicTextField(
                    value = code,
                    onValueChange = { newValue ->
                        code = newValue.filter { it.isDigit() }.take(OTP_LENGTH)
                        viewModel.clearError()
                    },
                    textStyle = LocalTextStyle.current.copy(color = Color.Transparent),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.NumberPassword,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = { submit() }),
                    cursorBrush = SolidColor(Color.Transparent),
                    singleLine = true,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(0f)
                        .focusRequester(focusRequester)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Pesan error (OTP salah, dll)
            AuthErrorMessage(message = viewModel.errorMessage)

            if (viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Tombol Verifikasi
            AuthPrimaryButton(
                text = "Verify",
                isLoading = isLoading,
                enabled = code.length == OTP_LENGTH,
                onClick = { submit() }
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Kirim ulang kode (aktif setelah timer habis)
            if (secondsLeft > 0) {
                Text(
                    text = "Resend code in ${formatCountdown(secondsLeft)}",
                    fontSize = 13.sp,
                    color = FilmverseLightGray
                )
            } else {
                TextButton(
                    onClick = {
                        viewModel.clearError()
                        secondsLeft = RESEND_COUNTDOWN_SECONDS
                        viewModel.resendOtp(email)
                    }
                ) {
                    Text(
                        text = "Resend code",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = FilmverseCrimsonRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Format timer hitung mundur menjadi "00:59".
 */
private fun formatCountdown(seconds: Int): String {
    val minutes = seconds / 60
    val remainingSeconds = seconds % 60
    return "%02d:%02d".format(minutes, remainingSeconds)
}

/** Jumlah digit OTP. */
private const val OTP_LENGTH = 6

/** Durasi timer kirim ulang kode (detik). */
private const val RESEND_COUNTDOWN_SECONDS = 60
