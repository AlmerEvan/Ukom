package com.example.filmversefe.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import com.example.filmversefe.ui.components.AuthErrorMessage
import com.example.filmversefe.ui.components.FilmVerseLogo
import com.example.filmversefe.ui.components.TurnstileChallenge
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import kotlinx.coroutines.delay

// ==========================================
// 1. PALET WARNA (Sama dengan Login & Register)
// ==========================================
private val ColorCinema900 = Color(0xFF0B0F17) // Background screen
private val ColorCinemaAccent = Color(0xFFE50914) // Merah FilmVerse
private val ColorCinemaAccentHover = Color(0xFFC10710) // Merah hover/press
private val ColorSlate400 = Color(0xFF94A3B8) // Warna teks label

// ==========================================
// 2. FONT: PLUS JAKARTA SANS
// ==========================================
private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val plusJakartaFontName = GoogleFont("Plus Jakarta Sans")

private val PlusJakartaSans = FontFamily(
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Light),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = plusJakartaFontName, fontProvider = googleFontProvider, weight = FontWeight.ExtraBold)
)

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Halaman Verifikasi OTP FILMVERSE.
 * Desain disamakan presisi dengan LoginScreen dan RegisterScreen:
 * - Logo FilmVerse dan ukuran/letak teks "Verify Code" sama dengan "Welcome back"
 * - Teks penjelas di bawah judul dihapus
 * - Kotak input OTP identik dengan input form login/register (background 0x0DFFFFFF, radius 16dp)
 * - Tombol Verify sama persis dengan tombol Sign In / Register
 * - Timer Resend Code format "Resend Code 00:00" dengan waktu lebih putih
 * - Saat waktu habis berubah menjadi tombol teks "Send"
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
    var captchaToken by remember { mutableStateOf<String?>(null) }
    var captchaResetKey by remember { mutableIntStateOf(0) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    val isLoading = viewModel.isLoading

    // Auto fokus ke input OTP saat halaman dibuka
    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    // Tampilkan status pengiriman kode. Saat email gagal dikirim (mode debug)
    // pesan ini memuat kode OTP sehingga verifikasi tetap bisa dilanjutkan.
    LaunchedEffect(viewModel.successMessage) {
        viewModel.successMessage?.let { message ->
            android.widget.Toast.makeText(
                context,
                message,
                android.widget.Toast.LENGTH_LONG
            ).show()
            viewModel.consumeSuccessMessage()
        }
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

    fun resend() {
        if (viewModel.requiresCaptcha && captchaToken.isNullOrBlank()) {
            android.widget.Toast.makeText(
                context,
                "Complete the CAPTCHA verification first.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return
        }

        val token = captchaToken.orEmpty()
        captchaToken = null
        captchaResetKey += 1
        viewModel.clearError()
        secondsLeft = RESEND_COUNTDOWN_SECONDS
        viewModel.resendOtp(email, token)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorCinema900)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        // Tombol Back di pojok kiri atas
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 12.dp, top = 8.dp)
                .size(44.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 412.dp)
                .padding(horizontal = 28.dp)
        ) {
            val minHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minHeight)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 32.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Grup Atas
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header: Logo FilmVerse + Judul "Verify Code" (ukuran dan letak sama persis seperti Login/Register)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FilmVerseLogo(fontSize = 36.sp)

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Verify Code",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                lineHeight = 28.sp,
                                letterSpacing = (-0.5).sp,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            )
                        )
                    }

                    // 6 kotak OTP: Disamakan persis dengan styling kotak form input Regis & Sign In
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
                                        .height(48.dp)
                                        .background(
                                            color = Color(0x0DFFFFFF),
                                            shape = RoundedCornerShape(16.dp)
                                        )
                                        .border(
                                            width = 1.dp,
                                            color = when {
                                                digit != null -> Color.White
                                                isActive -> Color.White.copy(alpha = 0.5f)
                                                else -> Color(0x1AFFFFFF)
                                            },
                                            shape = RoundedCornerShape(16.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit?.toString() ?: "",
                                        style = TextStyle(
                                            fontFamily = PlusJakartaSans,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            platformStyle = defaultPlatformStyle,
                                            lineHeightStyle = defaultLineHeightStyle
                                        )
                                    )
                                }
                            }
                        }

                        // Input transparan menangani ketikan dan paste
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

                    // Pesan error jika ada
                    AuthErrorMessage(message = viewModel.errorMessage)

                    if (viewModel.errorMessage != null) {
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Tombol Verify (Desain persis tombol Sign In / Register)
                    val isButtonEnabled = code.length == OTP_LENGTH && !isLoading
                    val verifyInteractionSource = remember { MutableInteractionSource() }
                    val isVerifyPressed by verifyInteractionSource.collectIsPressedAsState()
                    val verifyScale by animateFloatAsState(
                        targetValue = if (isVerifyPressed && isButtonEnabled) 0.985f else 1f,
                        label = "verifyButtonScale"
                    )
                    val verifyBgColor by animateColorAsState(
                        targetValue = when {
                            !isButtonEnabled -> ColorCinemaAccent.copy(alpha = 0.45f)
                            isVerifyPressed -> ColorCinemaAccentHover
                            else -> ColorCinemaAccent
                        },
                        label = "verifyButtonBg"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = verifyScale
                                scaleY = verifyScale
                            }
                            .background(
                                color = verifyBgColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = verifyInteractionSource,
                                indication = null,
                                enabled = isButtonEnabled,
                                onClick = { submit() }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    trackColor = Color.Transparent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "Verify",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.5.sp,
                                    lineHeight = 23.25.sp,
                                    letterSpacing = 0.sp,
                                    color = Color.White,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Timer kirim ulang kode / Tombol "Send" saat waktu habis
                    if (secondsLeft > 0) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = ColorSlate400,
                                        fontWeight = FontWeight.Medium
                                    )
                                ) {
                                    append("Resend Code ")
                                }
                                withStyle(
                                    SpanStyle(
                                        color = Color.White, // Waktu dibuat lebih putih
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append(formatCountdown(secondsLeft))
                                }
                            },
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontSize = 13.5.sp,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            ),
                            textAlign = TextAlign.Center
                        )
                    } else {
                        if (viewModel.requiresCaptcha) {
                            // Jarak widget Cloudflare dari teks hitung mundur
                            // dan dari tombol Send di bawahnya.
                            Spacer(modifier = Modifier.height(16.dp))
                            TurnstileChallenge(
                                flow = "register",
                                resetKey = captchaResetKey,
                                onToken = { captchaToken = it },
                                modifier = Modifier.padding(bottom = 16.dp)
                            )
                        }

                        TextButton(
                            onClick = { resend() }
                        ) {
                            Text(
                                text = "Send",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = ColorCinemaAccent,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }
                }

                // Spacer bawah
                Spacer(modifier = Modifier.height(16.dp))
            }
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
