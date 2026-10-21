package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.ui.components.AuthDivider
import com.example.filmversefe.ui.components.AuthErrorMessage
import com.example.filmversefe.ui.components.AuthFooterLink
import com.example.filmversefe.ui.components.AuthPrimaryButton
import com.example.filmversefe.ui.components.AuthTextField
import com.example.filmversefe.ui.components.FilmVerseLogo
import com.example.filmversefe.ui.components.GoogleSignInButton
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.Validators
import com.example.filmversefe.ui.viewmodel.AuthViewModel

/**
 * Halaman Login FILMVERSE (desain baru).
 *
 * Alur:
 * 1. User memasukkan email
 * 2. Validasi format email
 * 3. Langsung login (tanpa OTP) -> sesi dibuat -> navigasi ke Home
 *
 * Catatan: OTP hanya dipakai pada alur Registrasi.
 *
 * @param viewModel AuthViewModel untuk state & proses autentikasi
 * @param onRegisterClick Callback untuk pindah ke halaman Registrasi
 */
@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onRegisterClick: () -> Unit = {}
) {
    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    val isLoading = viewModel.isLoading

    fun submit() {
        val trimmed = email.trim()
        emailError = when {
            trimmed.isEmpty() -> "Email tidak boleh kosong"
            !Validators.isValidEmail(trimmed) -> "Format email tidak valid"
            else -> null
        }
        if (emailError != null) return

        focusManager.clearFocus()
        viewModel.loginWithEmail(trimmed)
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
            Spacer(modifier = Modifier.height(48.dp))

            // Logo FILMVERSE (Film tebal + Verse tipis)
            FilmVerseLogo(fontSize = 36.sp)

            Spacer(modifier = Modifier.height(32.dp))

            // Judul & subjudul
            Text(
                text = "Selamat datang kembali",
                style = MaterialTheme.typography.headlineSmall,
                color = FilmverseOffWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Masuk untuk melanjutkan menjelajah dunia film",
                style = MaterialTheme.typography.bodyMedium,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Kode OTP hanya diperlukan saat pendaftaran akun baru.",
                style = MaterialTheme.typography.bodySmall,
                color = FilmverseLightGray.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Input email
            AuthTextField(
                value = email,
                onValueChange = {
                    email = it
                    if (emailError != null) emailError = null
                    viewModel.clearError()
                },
                label = "EMAIL",
                placeholder = "nama@email.com",
                icon = Icons.Default.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Done,
                onImeAction = { submit() },
                isError = emailError != null
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pesan error
            AuthErrorMessage(message = emailError ?: viewModel.errorMessage)

            if (emailError != null || viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Tombol Masuk
            AuthPrimaryButton(
                text = "Masuk",
                isLoading = isLoading,
                onClick = { submit() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Pemisah
            AuthDivider()

            Spacer(modifier = Modifier.height(24.dp))

            // Login dengan Google (dummy)
            GoogleSignInButton(
                text = "Lanjutkan dengan Google",
                isLoading = isLoading,
                onClick = {
                    focusManager.clearFocus()
                    viewModel.signInWithGoogle()
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Link ke Registrasi
            AuthFooterLink(
                prefix = "Belum punya akun?",
                action = "Daftar",
                onActionClick = onRegisterClick
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
