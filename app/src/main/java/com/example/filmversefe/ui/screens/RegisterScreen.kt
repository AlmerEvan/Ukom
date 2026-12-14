@file:Suppress("DEPRECATION")

package com.example.filmversefe.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import com.example.filmversefe.ui.components.FieldStatus
import com.example.filmversefe.ui.components.FieldStatusIcon
import com.example.filmversefe.ui.components.TurnstileChallenge
import com.example.filmversefe.ui.components.statusOf
import com.example.filmversefe.ui.components.FilmVerseLogo
import com.example.filmversefe.ui.utils.Validators
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import java.util.Locale

// ==========================================
// 1. CONSTANTS WARNA (Tailwind Cinema Dark)
// ==========================================
private val ColorCinema900 = Color(0xFF0B0F17) // Background screen
private val ColorCinema850 = Color(0xFF101522) // Background input field & buttons
private val ColorCinema800 = Color(0xFF161D2B) // Background saat input fokus
private val ColorCinemaBorder = Color(0xFF2A364F) // Border input & tombol
private val ColorCinemaAccent = Color(0xFFE50914) // Merah FilmVerse
private val ColorCinemaAccentHover = Color(0xFFC10710) // Merah hover/press

private val ColorSlate100 = Color(0xFFF1F5F9) // Teks input
private val ColorSlate200 = Color(0xFFE2E8F0) // Teks tombol sekunder
private val ColorSlate400 = Color(0xFF94A3B8) // Label & prefix footer
private val ColorSlate500 = Color(0xFF64748B) // Placeholder & ikon input
private val ColorSlate800 = Color(0xFF1E293B) // Garis pemisah or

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

// ==========================================
// 3. GOOGLE VECTOR ICON
// ==========================================
private val GoogleIcon: ImageVector by lazy {
    val builder = ImageVector.Builder(
        name = "GoogleIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    val paths = listOf(
        Pair(Color(0xFF4285F4), "M23.745 12.27c0-.7-.06-1.4-.19-2.07H12v4.51h6.6c-.29 1.52-1.14 2.8-2.4 3.65v3.05h3.88c2.27-2.09 3.66-5.17 3.66-9.14z"),
        Pair(Color(0xFF34A853), "M12 24c3.24 0 5.95-1.08 7.93-2.91l-3.88-3.05c-1.08.72-2.45 1.16-4.05 1.16-3.12 0-5.77-2.1-6.72-4.93H1.25v3.15C3.26 21.36 7.33 24 12 24z"),
        Pair(Color(0xFFFBBC05), "M5.28 14.27c-.25-.72-.38-1.49-.38-2.27s.13-1.55.38-2.27V6.58H1.25C.45 8.18 0 10.03 0 12s.45 3.82 1.25 5.42l4.03-3.15z"),
        Pair(Color(0xFFEA4335), "M12 4.75c1.77 0 3.35.61 4.6 1.8l3.42-3.42C17.95 1.19 15.24 0 12 0 7.33 0 3.26 2.64 1.25 6.58l4.03 3.15c.95-2.83 3.6-4.98 6.72-4.98z")
    )
    for ((color, d) in paths) {
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = SolidColor(color)
        )
    }
    builder.build()
}

// ==========================================
// 4. HELPER COMPOSABLE: FIELD INPUT CINEMA
// ==========================================
@Composable
private fun CinemaInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    leadingIcon: ImageVector,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    status: FieldStatus = FieldStatus.None
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val textSelectionColors = TextSelectionColors(
        handleColor = ColorSlate400,
        backgroundColor = ColorSlate400.copy(alpha = 0.3f)
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        // Label
        Text(
            text = label,
            style = TextStyle(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 16.5.sp,
                letterSpacing = 1.1.sp,
                color = ColorSlate400,
                platformStyle = defaultPlatformStyle,
                lineHeightStyle = defaultLineHeightStyle
            )
        )

        Spacer(modifier = Modifier.height(6.dp))

        CompositionLocalProvider(LocalTextSelectionColors provides textSelectionColors) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                singleLine = true,
                cursorBrush = SolidColor(ColorSlate100),
                keyboardOptions = KeyboardOptions(
                    keyboardType = keyboardType,
                    imeAction = imeAction
                ),
                keyboardActions = KeyboardActions(
                    onNext = { onImeAction() },
                    onDone = { onImeAction() }
                ),
                visualTransformation = if (isPassword && !passwordVisible) {
                    PasswordVisualTransformation()
                } else {
                    VisualTransformation.None
                },
                textStyle = TextStyle(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.5.sp,
                    lineHeight = 21.75.sp,
                    letterSpacing = if (isPassword && !passwordVisible) 0.7.sp else 0.sp,
                    color = ColorSlate100,
                    platformStyle = defaultPlatformStyle,
                    lineHeightStyle = defaultLineHeightStyle
                ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Color(0x0DFFFFFF),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = Color(0x0DFFFFFF),
                                shape = RoundedCornerShape(16.dp)
                            ),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        // Ikon kiri
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = label,
                            tint = ColorSlate500,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .size(20.dp)
                                .align(Alignment.CenterStart)
                        )

                        // Area Teks & Placeholder
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    start = 48.dp,
                                    end = when {
                                        isPassword && status != FieldStatus.None -> 78.dp
                                        isPassword -> 48.dp
                                        status != FieldStatus.None -> 46.dp
                                        else -> 16.dp
                                    }
                                ),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (value.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = TextStyle(
                                        fontFamily = PlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.5.sp,
                                        lineHeight = 21.75.sp,
                                        letterSpacing = 0.sp,
                                        color = ColorSlate500,
                                        platformStyle = defaultPlatformStyle,
                                        lineHeightStyle = defaultLineHeightStyle
                                    )
                                )
                            }
                            innerTextField()
                        }

                        // Tanda validasi: centang hijau bila sesuai aturan,
                        // silang merah bila isinya belum memenuhi syarat.
                        if (status != FieldStatus.None) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = if (isPassword) 44.dp else 14.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                FieldStatusIcon(status = status)
                            }
                        }

                        // Tombol Toggle Password
                        if (isPassword) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 14.dp)
                                    .size(32.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        passwordVisible = !passwordVisible
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                    tint = ColorSlate500,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

// ==========================================
// 5. REGISTER SCREEN (UI ONLY)
// ==========================================
@Composable
fun RegisterScreen(
    name: String = "",
    onNameChange: (String) -> Unit = {},
    email: String = "",
    onEmailChange: (String) -> Unit = {},
    password: String = "",
    onPasswordChange: (String) -> Unit = {},
    isLoading: Boolean = false,
    showCaptcha: Boolean = false,
    captchaResetKey: Int = 0,
    onCaptchaTokenChange: (String?) -> Unit = {},
    onRegisterClick: () -> Unit = {},
    onGoogleClick: () -> Unit = {},
    onCinemaPartnerClick: () -> Unit = {},
    onSignInClick: () -> Unit = {}
) {
    val focusManager = LocalFocusManager.current

    // Tanda validasi di dalam kotak form (dipakai field di layar ini).
    val nameStatus = statusOf(name, Validators.isValidPersonName(name))
    val emailStatus = statusOf(email, Validators.isValidEmail(email))
    val passwordStatus = statusOf(password, Validators.isStrongPassword(password))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorCinema900)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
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
                    // Header: Logo FilmVerse (teks persis seperti di LoginScreen, tanpa efek glow) + Judul
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        FilmVerseLogo(fontSize = 36.sp)

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "Create a new account",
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

                    // Form Fields (jarak antar field 16dp)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Field 1: Name
                        CinemaInputField(
                            value = name,
                            onValueChange = onNameChange,
                            label = "NAME",
                            placeholder = "Full name",
                            leadingIcon = Icons.Outlined.Person,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = nameStatus
                        )

                        // Field 2: Email
                        CinemaInputField(
                            value = email,
                            onValueChange = onEmailChange,
                            label = "EMAIL",
                            placeholder = "nama@email.com",
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = emailStatus
                        )

                        // Field 3: Password
                        CinemaInputField(
                            value = password,
                            onValueChange = onPasswordChange,
                            label = "PASSWORD",
                            placeholder = "••••••••",
                            leadingIcon = Icons.Outlined.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done,
                            onImeAction = {
                                focusManager.clearFocus()
                                onRegisterClick()
                            },
                            status = passwordStatus
                        )
                    }

                    if (showCaptcha) {
                        Spacer(modifier = Modifier.height(12.dp))
                        TurnstileChallenge(
                            flow = "register",
                            resetKey = captchaResetKey,
                            onToken = onCaptchaTokenChange
                        )
                    }

                    // Gap antara form password dengan tombol register
                    Spacer(modifier = Modifier.height(24.dp))

                    // 1. Tombol Register (Merah)
                    val registerInteractionSource = remember { MutableInteractionSource() }
                    val isRegisterPressed by registerInteractionSource.collectIsPressedAsState()
                    val registerScale by animateFloatAsState(
                        targetValue = if (isRegisterPressed && !isLoading) 0.985f else 1f,
                        label = "registerButtonScale"
                    )
                    val registerBgColor by animateColorAsState(
                        targetValue = if (isRegisterPressed && !isLoading) ColorCinemaAccentHover else ColorCinemaAccent,
                        label = "registerButtonBg"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = registerScale
                                scaleY = registerScale
                            }
                            .background(
                                color = registerBgColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = registerInteractionSource,
                                indication = null,
                                enabled = !isLoading,
                                onClick = onRegisterClick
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
                                text = "Register",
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

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Tombol Register with Google (Tepat di bawah tombol Register)
                    val googleInteractionSource = remember { MutableInteractionSource() }
                    val isGooglePressed by googleInteractionSource.collectIsPressedAsState()
                    val googleScale by animateFloatAsState(
                        targetValue = if (isGooglePressed) 0.985f else 1f,
                        label = "googleButtonScale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = googleScale
                                scaleY = googleScale
                            }
                            .background(
                                color = ColorCinema850,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = ColorCinemaBorder.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = googleInteractionSource,
                                indication = null,
                                onClick = onGoogleClick
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = GoogleIcon,
                                contentDescription = "Google",
                                modifier = Modifier.size(20.dp),
                                tint = Color.Unspecified
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Register with Google",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.75.sp,
                                    letterSpacing = 0.sp,
                                    color = ColorSlate200,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }

                    // 3. Garis "or"
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 18.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth(),
                            thickness = 1.dp,
                            color = ColorSlate800
                        )
                        Text(
                            text = "or",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.5.sp,
                                lineHeight = 18.75.sp,
                                letterSpacing = 0.sp,
                                color = ColorSlate500,
                                platformStyle = defaultPlatformStyle,
                                lineHeightStyle = defaultLineHeightStyle
                            ),
                            modifier = Modifier
                                .background(ColorCinema900)
                                .padding(horizontal = 12.dp)
                        )
                    }

                    // 4. Tombol Cinema Partner (Pindahan dari Login, desain sama persis dengan Google Button tapi icon kotak film)
                    val cinemaInteractionSource = remember { MutableInteractionSource() }
                    val isCinemaPressed by cinemaInteractionSource.collectIsPressedAsState()
                    val cinemaScale by animateFloatAsState(
                        targetValue = if (isCinemaPressed) 0.985f else 1f,
                        label = "cinemaButtonScale"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = cinemaScale
                                scaleY = cinemaScale
                            }
                            .background(
                                color = ColorCinema850,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = ColorCinemaBorder.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = cinemaInteractionSource,
                                indication = null,
                                onClick = onCinemaPartnerClick
                            )
                            .padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Movie,
                                contentDescription = "Cinema Partner",
                                modifier = Modifier.size(20.dp),
                                tint = ColorCinemaAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Cinema Partner",
                                style = TextStyle(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.5.sp,
                                    lineHeight = 21.75.sp,
                                    letterSpacing = 0.sp,
                                    color = ColorSlate200,
                                    platformStyle = defaultPlatformStyle,
                                    lineHeightStyle = defaultLineHeightStyle
                                )
                            )
                        }
                    }
                }

                // Footer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Already have an account?",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.5.sp,
                            lineHeight = 20.25.sp,
                            letterSpacing = 0.sp,
                            color = ColorSlate400,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Sign In",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            lineHeight = 20.25.sp,
                            letterSpacing = 0.sp,
                            color = Color.White,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        ),
                        modifier = Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onSignInClick
                        )
                    )
                }
            }
        }
    }
}

// ==========================================
// 6. SCREEN OVERLOAD (INTEGRASI PROYEK)
// ==========================================
@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onOtpRequested: (email: String, name: String?) -> Unit = { _, _ -> },
    onLoginClick: () -> Unit = {},
    onRegisterCinemaOwnerClick: () -> Unit = {}
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var captchaToken by remember { mutableStateOf<String?>(null) }
    var captchaResetKey by remember { mutableStateOf(0) }
    var pendingGoogleCaptchaToken by remember { mutableStateOf<String?>(null) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current

    val isLoading = viewModel.isLoading

    fun consumeCaptchaToken(): String? {
        if (!viewModel.requiresCaptcha) return ""
        val token = captchaToken
        if (token.isNullOrBlank()) {
            android.widget.Toast.makeText(
                context,
                "Complete the CAPTCHA verification first.",
                android.widget.Toast.LENGTH_SHORT
            ).show()
            return null
        }
        captchaToken = null
        captchaResetKey += 1
        return token
    }

    val otpRequested = viewModel.otpRequested

    val googleSignInClient = remember {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestProfile()
            .build()
        GoogleSignIn.getClient(context, gso)
    }

    // AccountManager launcher — primary path
    val accountPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val selectedEmail = result.data?.getStringExtra(android.accounts.AccountManager.KEY_ACCOUNT_NAME)
        if (!selectedEmail.isNullOrBlank()) {
            val derivedName = selectedEmail.substringBefore('@')
                .replace('.', ' ').replace('_', ' ')
                .split(" ").filter { it.isNotBlank() }
                .joinToString(" ") { it.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase(Locale.ROOT) else c.toString() } }
            viewModel.signInWithGoogleAccount(
                email = selectedEmail,
                name = derivedName,
                captchaToken = pendingGoogleCaptchaToken.orEmpty()
            )
            pendingGoogleCaptchaToken = null
        }
    }

    // Google Sign-In launcher — fallback
    val googleSignInLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode != android.app.Activity.RESULT_OK) return@rememberLauncherForActivityResult
        val data = result.data ?: return@rememberLauncherForActivityResult
        try {
            val task = GoogleSignIn.getSignedInAccountFromIntent(data)
            val account = if (task.isSuccessful) task.result else task.getResult(ApiException::class.java)
            val selectedEmail = account?.email ?: return@rememberLauncherForActivityResult
            val selectedName = account.displayName ?: account.givenName
            viewModel.signInWithGoogleAccount(
                email = selectedEmail,
                name = selectedName,
                idToken = account.idToken,
                photoUrl = account.photoUrl?.toString(),
                captchaToken = pendingGoogleCaptchaToken.orEmpty()
            )
            pendingGoogleCaptchaToken = null
        } catch (_: Exception) {
            return@rememberLauncherForActivityResult
        }
    }

    LaunchedEffect(otpRequested) {
        if (otpRequested) {
            val target = viewModel.pendingEmail.orEmpty()
            val registeredName = viewModel.pendingName
            viewModel.consumeOtpRequested()
            if (target.isNotEmpty()) {
                onOtpRequested(target, registeredName)
            }
        }
    }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { error ->
            android.widget.Toast.makeText(context, error, android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    fun submit() {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val trimmedPassword = password.trim()

        // Bila masih ada field bertanda silang, proses berhenti dan alasannya
        // ditampilkan lewat toast.
        Validators.nameProblem(trimmedName)?.let { problem ->
            android.widget.Toast.makeText(context, "Cannot continue: $problem", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        Validators.emailProblem(trimmedEmail)?.let { problem ->
            android.widget.Toast.makeText(context, "Cannot continue: $problem", android.widget.Toast.LENGTH_SHORT).show()
            return
        }
        Validators.passwordProblem(trimmedPassword)?.let { problem ->
            android.widget.Toast.makeText(context, "Cannot continue: $problem", android.widget.Toast.LENGTH_SHORT).show()
            return
        }

        val token = consumeCaptchaToken() ?: return
        focusManager.clearFocus()
        viewModel.requestRegisterOtp(trimmedName, trimmedEmail, trimmedPassword, token)
    }

    RegisterScreen(
        name = name,
        onNameChange = { name = it },
        email = email,
        onEmailChange = { email = it },
        password = password,
        onPasswordChange = { password = it },
        isLoading = isLoading,
        showCaptcha = viewModel.requiresCaptcha,
        captchaResetKey = captchaResetKey,
        onCaptchaTokenChange = { captchaToken = it },
        onRegisterClick = { submit() },
        onGoogleClick = {
            focusManager.clearFocus()
            val captcha = consumeCaptchaToken() ?: return@RegisterScreen
            pendingGoogleCaptchaToken = captcha
            try {
                val intent = android.accounts.AccountManager.newChooseAccountIntent(
                    null, null, arrayOf("com.google"), null, null, null, null
                )
                accountPickerLauncher.launch(intent)
            } catch (_: Exception) {
                try {
                    googleSignInClient.signOut().addOnCompleteListener {
                        googleSignInLauncher.launch(googleSignInClient.signInIntent)
                    }
                } catch (e: Exception) {
                    android.widget.Toast.makeText(context, "Cannot open Google account picker", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        },
        onCinemaPartnerClick = onRegisterCinemaOwnerClick,
        onSignInClick = onLoginClick
    )
}

// ==========================================
// 7. PREVIEW
// ==========================================
@Preview(
    name = "Register Screen Preview",
    showBackground = true,
    backgroundColor = 0xFF0B0F17,
    widthDp = 390,
    heightDp = 844
)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(
        name = "",
        email = "",
        password = "",
        isLoading = false
    )
}
