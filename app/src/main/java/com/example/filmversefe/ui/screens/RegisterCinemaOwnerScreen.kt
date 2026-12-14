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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.filmversefe.R
import com.example.filmversefe.ui.components.TurnstileChallenge
import com.example.filmversefe.ui.components.FieldStatus
import com.example.filmversefe.ui.components.FieldStatusIcon
import com.example.filmversefe.ui.components.statusOf
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.Validators
import com.example.filmversefe.ui.viewmodel.RegisterCinemaOwnerViewModel

// ==========================================
// 1. CONSTANTS WARNA
// ==========================================
private val ColorCinema900 = Color(0xFF0B0F17) // Background screen
private val ColorCinemaAccent = Color(0xFFE50914) // Merah FilmVerse
private val ColorCinemaAccentHover = Color(0xFFC10710) // Merah hover/press

private val ColorSlate100 = Color(0xFFF1F5F9) // Teks input
private val ColorSlate400 = Color(0xFF94A3B8) // Label
private val ColorSlate500 = Color(0xFF64748B) // Placeholder & ikon input
private val ColorSlate800 = Color(0xFF1E293B) // Garis divider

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

private val interFontName = GoogleFont("Inter")

private val InterFont = FontFamily(
    Font(googleFont = interFontName, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = interFontName, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = interFontName, fontProvider = googleFontProvider, weight = FontWeight.SemiBold)
)

private val defaultPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val defaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

// ==========================================
// 3. HELPER COMPOSABLE: FIELD INPUT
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
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = label,
                            tint = ColorSlate500,
                            modifier = Modifier
                                .padding(start = 16.dp)
                                .size(20.dp)
                                .align(Alignment.CenterStart)
                        )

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
// 4. SCREEN DAFTARKAN BIOSKOP (CINEMA PARTNER)
// ==========================================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterCinemaOwnerScreen(
    viewModel: RegisterCinemaOwnerViewModel,
    onBackClick: () -> Unit,
    onSuccess: () -> Unit
) {
    val isSuccess = viewModel.isSuccess
    val focusManager = LocalFocusManager.current
    var showInfoDialog by remember { mutableStateOf(false) }
    var captchaToken by remember { mutableStateOf<String?>(null) }
    var captchaResetKey by remember { mutableStateOf(0) }

    fun submit() {
        val token = captchaToken.orEmpty()
        if (viewModel.submit(token) && viewModel.requiresCaptcha) {
            captchaToken = null
            captchaResetKey += 1
        }
    }

    // Tanda validasi di dalam setiap kotak form.
    val ownerNameStatus = statusOf(viewModel.ownerName, Validators.isValidPersonName(viewModel.ownerName))
    val emailStatus = statusOf(viewModel.email, Validators.isValidEmail(viewModel.email))
    val passwordStatus = statusOf(viewModel.password, Validators.isStrongPassword(viewModel.password))
    val confirmStatus = statusOf(
        viewModel.passwordConfirmation,
        viewModel.passwordConfirmation.isNotEmpty() &&
            viewModel.passwordConfirmation == viewModel.password
    )
    val cinemaNameStatus = statusOf(viewModel.cinemaName, viewModel.cinemaName.trim().length >= 3)
    val cityStatus = statusOf(viewModel.city, Validators.isValidPersonName(viewModel.city))
    val addressStatus = statusOf(viewModel.address, viewModel.address.trim().length >= 5)
    val phoneStatus = statusOf(
        viewModel.phone,
        viewModel.phone.count { it.isDigit() } in 8..15
    )

    LaunchedEffect(isSuccess) {
        if (isSuccess) {
            onSuccess()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorCinema900)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Bar: sama persis seperti Studio Location (CinemaPickerScreen)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onBackClick,
                    modifier = Modifier.align(Alignment.CenterStart)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = FilmverseOffWhite
                    )
                }

                Text(
                    text = "Cinema Partner",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Light,
                        letterSpacing = 0.2.sp,
                        color = FilmverseLightGray,
                        textAlign = TextAlign.Center
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 48.dp)
                )

                IconButton(
                    onClick = { showInfoDialog = true },
                    modifier = Modifier.align(Alignment.CenterEnd)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = "Cinema Partner Info",
                        tint = FilmverseLightGray
                    )
                }
            }

            HorizontalDivider(
                color = ColorSlate800,
                thickness = 0.5.dp
            )

            // Content Form
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .navigationBarsPadding()
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 412.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 28.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Section 1: Owner Information
                    Text(
                        text = "Owner Information",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.3).sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CinemaInputField(
                            value = viewModel.ownerName,
                            onValueChange = viewModel::onOwnerNameChange,
                            label = "OWNER FULL NAME",
                            placeholder = "e.g., John Doe",
                            leadingIcon = Icons.Outlined.Person,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = ownerNameStatus
                        )

                        CinemaInputField(
                            value = viewModel.email,
                            onValueChange = viewModel::onEmailChange,
                            label = "OWNER EMAIL",
                            placeholder = "owner@cinema.com",
                            leadingIcon = Icons.Outlined.Email,
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = emailStatus
                        )

                        CinemaInputField(
                            value = viewModel.password,
                            onValueChange = viewModel::onPasswordChange,
                            label = "PASSWORD",
                            placeholder = "••••••••",
                            leadingIcon = Icons.Outlined.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = passwordStatus
                        )

                        CinemaInputField(
                            value = viewModel.passwordConfirmation,
                            onValueChange = viewModel::onPasswordConfirmationChange,
                            label = "CONFIRM PASSWORD",
                            placeholder = "••••••••",
                            leadingIcon = Icons.Outlined.Lock,
                            isPassword = true,
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = confirmStatus
                        )
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // Section 2: Cinema Details
                    Text(
                        text = "Cinema Details",
                        style = TextStyle(
                            fontFamily = PlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            letterSpacing = (-0.3).sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            platformStyle = defaultPlatformStyle,
                            lineHeightStyle = defaultLineHeightStyle
                        ),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CinemaInputField(
                            value = viewModel.cinemaName,
                            onValueChange = viewModel::onCinemaNameChange,
                            label = "CINEMA NAME",
                            placeholder = "e.g., Grand Cinema XXI",
                            leadingIcon = Icons.Outlined.Movie,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = cinemaNameStatus
                        )

                        CinemaInputField(
                            value = viewModel.city,
                            onValueChange = viewModel::onCityChange,
                            label = "CITY",
                            placeholder = "e.g., Central Jakarta",
                            leadingIcon = Icons.Outlined.LocationCity,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = cityStatus
                        )

                        CinemaInputField(
                            value = viewModel.address,
                            onValueChange = viewModel::onAddressChange,
                            label = "FULL ADDRESS",
                            placeholder = "e.g., Jl. Sudirman No. 1",
                            leadingIcon = Icons.Outlined.Place,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next,
                            onImeAction = { focusManager.moveFocus(FocusDirection.Down) },
                            status = addressStatus
                        )

                        CinemaInputField(
                            value = viewModel.phone,
                            onValueChange = viewModel::onPhoneChange,
                            label = "CINEMA PHONE NUMBER",
                            placeholder = "e.g., 021-23580001",
                            leadingIcon = Icons.Outlined.Phone,
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Done,
                            onImeAction = {
                                focusManager.clearFocus()
                                submit()
                            },
                            status = phoneStatus
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    if (viewModel.requiresCaptcha) {
                        // Jarak widget Cloudflare dari kotak form dan tombol kirim
                        Spacer(modifier = Modifier.height(20.dp))
                        TurnstileChallenge(
                            flow = "cinema-owner",
                            resetKey = captchaResetKey,
                            onToken = { captchaToken = it },
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                    }

                    // Error message
                    if (viewModel.errorMessage != null) {
                        Text(
                            text = viewModel.errorMessage ?: "",
                            style = TextStyle(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.sp,
                                color = Color(0xFFFF6B6B),
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                        )
                    }

                    // Submit Button (Merah FilmVerse)
                    val submitInteractionSource = remember { MutableInteractionSource() }
                    val isSubmitPressed by submitInteractionSource.collectIsPressedAsState()
                    val submitScale by animateFloatAsState(
                        targetValue = if (isSubmitPressed && !viewModel.isLoading) 0.985f else 1f,
                        label = "submitCinemaScale"
                    )
                    val submitBgColor by animateColorAsState(
                        targetValue = if (isSubmitPressed && !viewModel.isLoading) ColorCinemaAccentHover else ColorCinemaAccent,
                        label = "submitCinemaBg"
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .graphicsLayer {
                                scaleX = submitScale
                                scaleY = submitScale
                            }
                            .background(
                                color = submitBgColor,
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable(
                                interactionSource = submitInteractionSource,
                                indication = null,
                                enabled = !viewModel.isLoading,
                                onClick = {
                                    focusManager.clearFocus()
                                    submit()
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            if (viewModel.isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    trackColor = Color.Transparent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                            }
                            Text(
                                text = "Register Cinema",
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

                    Spacer(modifier = Modifier.height(36.dp))
                }
            }
        }
    }

    // Pop Up Info: Mengenai fitur Cinema Partner (ModalBottomSheet seragam dengan popup lain)
    if (showInfoDialog) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showInfoDialog = false },
            sheetState = sheetState,
            containerColor = FilmverseDarkSlateGray,
            tonalElevation = 0.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 32.dp)
            ) {
                // Judul format center tengah
                Text(
                    text = "Cinema Partner Program",
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 17.sp,
                        color = FilmverseOffWhite,
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Garis tipis di bawah teks judul
                HorizontalDivider(
                    color = FilmverseBorder.copy(alpha = 0.5f),
                    thickness = 0.5.dp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Teks penjelasan program: font sama dengan synopsis (InterFont), format paragraf rata kiri seperti synopsis
                Text(
                    text = "Join as an official FilmVerse Cinema Partner to list your cinemas, manage movie schedules, and connect with moviegoers seamlessly. All registration submissions are reviewed and verified by our administrative team before approval.",
                    style = TextStyle(
                        fontFamily = InterFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.5.sp,
                        lineHeight = 22.sp,
                        color = FilmverseLightGray,
                        textAlign = TextAlign.Start,
                        platformStyle = defaultPlatformStyle,
                        lineHeightStyle = defaultLineHeightStyle
                    )
                )
            }
        }
    }
}
