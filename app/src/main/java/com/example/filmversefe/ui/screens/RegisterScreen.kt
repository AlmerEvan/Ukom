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
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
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
 * Halaman Registrasi FILMVERSE (desain baru).
 *
 * Alur:
 * 1. User memasukkan nama & email
 * 2. Validasi nama (wajib) dan format email
 * 3. Kode OTP dikirim ke email tersebut (dummy, kode valid = 123456)
 *
 * @param viewModel AuthViewModel untuk state & proses autentikasi
 * @param onOtpRequested Callback saat kode OTP berhasil diminta
 * @param onLoginClick Callback untuk pindah ke halaman Login
 */
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onOtpRequested: (email: String, name: String?) -> Unit = { _, _ -> },
    onLoginClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var nameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current

    val isLoading = viewModel.isLoading
    val otpRequested = viewModel.otpRequested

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

    // Navigasi ke halaman verifikasi OTP ketika kode berhasil diminta
    LaunchedEffect(otpRequested) {
        if (otpRequested) {
            val target = viewModel.pendingEmail.orEmpty()
            val registeredName = viewModel.pendingName
            viewModel.consumeOtpRequested()
            if (target.isNotEmpty()) {
                // Nama ikut dibawa agar akun dapat didaftarkan setelah OTP valid
                onOtpRequested(target, registeredName)
            }
        }
    }

    fun submit() {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()

        nameError = if (trimmedName.isEmpty()) "Name cannot be empty" else null
        emailError = when {
            trimmedEmail.isEmpty() -> "Email cannot be empty"
            !Validators.isValidEmail(trimmedEmail) -> "Invalid email format"
            else -> null
        }
        if (nameError != null || emailError != null) return

        focusManager.clearFocus()
        viewModel.requestRegisterOtp(trimmedName, trimmedEmail)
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
                text = "Create a new account",
                style = MaterialTheme.typography.headlineSmall,
                color = FilmverseOffWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Register to save your favorite movies",
                style = MaterialTheme.typography.bodyMedium,
                color = FilmverseLightGray,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Input nama
            AuthTextField(
                value = name,
                onValueChange = {
                    name = it
                    if (nameError != null) nameError = null
                    viewModel.clearError()
                },
                label = "NAME",
                placeholder = "Full name",
                icon = Icons.Default.Person,
                keyboardType = KeyboardType.Text,
                imeAction = ImeAction.Next,
                onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                isError = nameError != null
            )

            Spacer(modifier = Modifier.height(20.dp))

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
            AuthErrorMessage(message = emailError ?: nameError ?: viewModel.errorMessage)

            if (emailError != null || nameError != null || viewModel.errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Tombol Daftar
            AuthPrimaryButton(
                text = "Register",
                isLoading = isLoading,
                onClick = { submit() }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Pemisah
            AuthDivider()

            Spacer(modifier = Modifier.height(24.dp))

            // Registrasi dengan Google (menampilkan pop up resmi Google dengan foto profil, nama, dan email)
            GoogleSignInButton(
                text = "Register with Google",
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

            // Link ke Login
            AuthFooterLink(
                prefix = "Already have an account?",
                action = "Sign In",
                onActionClick = onLoginClick
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
