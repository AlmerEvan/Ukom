@file:Suppress("DEPRECATION")

package com.example.filmversefe.ui.screens

import android.accounts.AccountManager
import android.app.Activity
import java.util.Locale
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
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

    val context = LocalContext.current
    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val data = result.data ?: return@rememberLauncherForActivityResult
        var selectedEmail: String? = null
        var selectedName: String? = null
        var idToken: String? = null
        var photoUrl: String? = null

        // 1. Coba baca dari Google Identity SDK (jika berhasil)
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = if (task.isSuccessful) task.result else task.getResult(ApiException::class.java)
            selectedEmail = account?.email
            selectedName = account?.displayName ?: account?.givenName
            idToken = account?.idToken
            photoUrl = account?.photoUrl?.toString()
        } catch (_: Exception) {}

        // 2. Extra fallback: parcelable GoogleSignInAccount
        if (selectedEmail.isNullOrBlank()) {
            try {
                @Suppress("DEPRECATION")
                val account = data.getParcelableExtra<GoogleSignInAccount>("googleSignInAccount")
                if (account != null) {
                    selectedEmail = account.email
                    selectedName = account.displayName ?: account.givenName
                    idToken = account.idToken
                    photoUrl = account.photoUrl?.toString()
                }
            } catch (_: Exception) {}
        }

        // 3. Fallback scan extras untuk format email
        if (selectedEmail.isNullOrBlank()) {
            val extras = data.extras
            if (extras != null) {
                for (key in extras.keySet()) {
                    val value = extras.getString(key)
                    if (value != null && value.contains("@") && value.contains(".")) {
                        selectedEmail = value
                        break
                    }
                }
            }
        }

        if (!selectedEmail.isNullOrBlank()) {
            if (selectedName.isNullOrBlank()) {
                selectedName = selectedEmail.substringBefore('@')
                    .replace('.', ' ')
                    .replace('_', ' ')
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .joinToString(" ") { word ->
                        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() }
                    }
            }
            viewModel.signInWithGoogleAccount(
                email = selectedEmail,
                name = selectedName,
                idToken = idToken,
                photoUrl = photoUrl
            )
        } else {
            viewModel.signInWithGoogle()
        }
    }

    fun submit() {
        val trimmed = email.trim()
        emailError = when {
            trimmed.isEmpty() -> "Email cannot be empty"
            !Validators.isValidEmail(trimmed) -> "Invalid email format"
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
                text = "Welcome back",
                style = MaterialTheme.typography.headlineSmall,
                color = FilmverseOffWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Sign in to continue exploring the world of film",
                style = MaterialTheme.typography.bodyMedium,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "OTP code is only required when registering a new account.",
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
                text = "Sign In",
                isLoading = isLoading,
                onClick = { submit() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Pemisah
            AuthDivider()

            Spacer(modifier = Modifier.height(24.dp))

            // Login dengan Google (menampilkan pop up resmi Google dengan foto profil, nama, dan email)
            GoogleSignInButton(
                text = "Continue with Google",
                isLoading = isLoading,
                onClick = {
                    focusManager.clearFocus()
                    try {
                        googleSignInClient.signOut().addOnCompleteListener {
                            googleSignInLauncher.launch(googleSignInClient.signInIntent)
                        }
                    } catch (_: Exception) {
                        try {
                            googleSignInLauncher.launch(googleSignInClient.signInIntent)
                        } catch (_: Exception) {
                            viewModel.signInWithGoogle()
                        }
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Link ke Registrasi
            AuthFooterLink(
                prefix = "Don't have an account?",
                action = "Register",
                onActionClick = onRegisterClick
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
