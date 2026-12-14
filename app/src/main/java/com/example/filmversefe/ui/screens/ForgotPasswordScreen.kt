package com.example.filmversefe.ui.screens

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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Password
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.filmversefe.R
import com.example.filmversefe.ui.components.FieldStatus
import com.example.filmversefe.ui.components.FieldStatusIcon
import com.example.filmversefe.ui.components.statusOf
import com.example.filmversefe.ui.utils.Validators
import com.example.filmversefe.ui.viewmodel.ForgotPasswordViewModel
import kotlinx.coroutines.delay

// ==========================================
// Palette & font (sama dengan screen Login/Register)
// ==========================================
private val ColorCinema900 = Color(0xFF0B0F17)
private val ColorCinemaAccent = Color(0xFFE50914)
private val ColorCinemaAccentHover = Color(0xFFC10710)

private val ColorSlate100 = Color(0xFFF1F5F9)
private val ColorSlate400 = Color(0xFF94A3B8)
private val ColorSlate500 = Color(0xFF64748B)

private val ForgotErrorColor = Color(0xFFF87171)

private val forgotGoogleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val forgotPlusJakartaFontName = GoogleFont("Plus Jakarta Sans")

private val ForgotPlusJakartaSans = FontFamily(
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.Light),
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.Bold),
    Font(googleFont = forgotPlusJakartaFontName, fontProvider = forgotGoogleFontProvider, weight = FontWeight.ExtraBold)
)

private val forgotPlatformStyle = PlatformTextStyle(includeFontPadding = false)
private val forgotLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Input teks dengan label + ikon, identik dengan field pada layar Login/Register.
 */
@Composable
private fun ForgotPasswordInputField(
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
                fontFamily = ForgotPlusJakartaSans,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                lineHeight = 16.5.sp,
                letterSpacing = 1.1.sp,
                color = ColorSlate400,
                platformStyle = forgotPlatformStyle,
                lineHeightStyle = forgotLineHeightStyle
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
                    fontFamily = ForgotPlusJakartaSans,
                    fontWeight = FontWeight.Normal,
                    fontSize = 14.5.sp,
                    lineHeight = 21.75.sp,
                    letterSpacing = if (isPassword && !passwordVisible) 0.7.sp else 0.sp,
                    color = ColorSlate100,
                    platformStyle = forgotPlatformStyle,
                    lineHeightStyle = forgotLineHeightStyle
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
                                        fontFamily = ForgotPlusJakartaSans,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 14.5.sp,
                                        lineHeight = 21.75.sp,
                                        letterSpacing = 0.sp,
                                        color = ColorSlate500,
                                        platformStyle = forgotPlatformStyle,
                                        lineHeightStyle = forgotLineHeightStyle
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

/**
 * Screen lupa password 3 langkah dengan desain sama seperti Login/Register:
 * 1. Masukkan email
 * 2. Masukkan kode OTP yang dikirim ke email
 * 3. Buat password baru
 */
@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel,
    onBackToSignIn: () -> Unit = {}
) {
    val step = viewModel.step
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val infoMessage = viewModel.infoMessage
    val isCompleted = viewModel.isCompleted

    // Tanda validasi di dalam setiap kotak form.
    val emailStatus = statusOf(viewModel.email, Validators.isValidEmail(viewModel.email))
    val otpStatus = statusOf(viewModel.otp, viewModel.otp.length == 6)
    val newPasswordStatus = statusOf(
        viewModel.newPassword,
        Validators.isStrongPassword(viewModel.newPassword)
    )
    val confirmPasswordStatus = statusOf(
        viewModel.confirmPassword,
        viewModel.confirmPassword.isNotEmpty() &&
            viewModel.confirmPassword == viewModel.newPassword
    )

    // Hitung mundur kirim ulang kode (60 detik)
    var resendCooldown by remember { mutableIntStateOf(0) }

    LaunchedEffect(step) {
        if (step == ForgotPasswordViewModel.Step.OTP) {
            resendCooldown = 60
        }
    }

    // Selesai reset password: langsung kembali ke layar Sign In,
    // tanpa halaman konfirmasi perantara.
    LaunchedEffect(isCompleted) {
        if (isCompleted) onBackToSignIn()
    }

    LaunchedEffect(resendCooldown) {
        if (resendCooldown > 0) {
            delay(1000)
            resendCooldown -= 1
        }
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
                    .padding(top = 12.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(32.dp))

                    // Judul + deskripsi per langkah
                    Text(
                        text = when {
                            isCompleted -> "Password updated"
                            step == ForgotPasswordViewModel.Step.EMAIL -> "Forgot password?"
                            step == ForgotPasswordViewModel.Step.OTP -> "Verify your email"
                            else -> "Create new password"
                        },
                        style = TextStyle(
                            fontFamily = ForgotPlusJakartaSans,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            lineHeight = 28.sp,
                            letterSpacing = (-0.5).sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            platformStyle = forgotPlatformStyle,
                            lineHeightStyle = forgotLineHeightStyle
                        )
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    when {
                        step == ForgotPasswordViewModel.Step.EMAIL -> {
                            ForgotPasswordInputField(
                                value = viewModel.email,
                                onValueChange = viewModel::updateEmail,
                                label = "EMAIL",
                                placeholder = "name@email.com",
                                leadingIcon = Icons.Outlined.Email,
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Done,
                                onImeAction = { viewModel.sendOtp() },
                                status = emailStatus
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            ForgotPasswordPrimaryButton(
                                label = "Send code",
                                isLoading = isLoading,
                                enabled = !isLoading,
                                onClick = viewModel::sendOtp
                            )

                            ForgotMessages(errorMessage = errorMessage, infoMessage = null)
                        }

                        step == ForgotPasswordViewModel.Step.OTP -> {
                            ForgotPasswordInputField(
                                value = viewModel.otp,
                                onValueChange = viewModel::updateOtp,
                                label = "VERIFICATION CODE",
                                placeholder = "6-digit code",
                                leadingIcon = Icons.Outlined.Password,
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                                onImeAction = { viewModel.verifyOtp() },
                                status = otpStatus
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                val canResend = resendCooldown == 0 && !isLoading
                                Text(
                                    text = if (resendCooldown > 0) {
                                        "Resend code in ${resendCooldown}s"
                                    } else {
                                        "Resend code"
                                    },
                                    style = TextStyle(
                                        fontFamily = ForgotPlusJakartaSans,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.5.sp,
                                        lineHeight = 18.75.sp,
                                        color = if (canResend) ColorSlate100 else ColorSlate500,
                                        platformStyle = forgotPlatformStyle,
                                        lineHeightStyle = forgotLineHeightStyle
                                    ),
                                    modifier = Modifier
                                        .clickable(enabled = canResend) { viewModel.sendOtp() }
                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            ForgotPasswordPrimaryButton(
                                label = "Verify code",
                                isLoading = isLoading,
                                enabled = !isLoading && viewModel.otp.length == 6,
                                onClick = viewModel::verifyOtp
                            )

                            ForgotMessages(errorMessage = errorMessage, infoMessage = infoMessage)
                        }

                        else -> {
                            ForgotPasswordInputField(
                                value = viewModel.newPassword,
                                onValueChange = viewModel::updateNewPassword,
                                label = "NEW PASSWORD",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Outlined.Lock,
                                isPassword = true,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Next,
                                status = newPasswordStatus
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            ForgotPasswordInputField(
                                value = viewModel.confirmPassword,
                                onValueChange = viewModel::updateConfirmPassword,
                                label = "CONFIRM PASSWORD",
                                placeholder = "••••••••",
                                leadingIcon = Icons.Outlined.Lock,
                                isPassword = true,
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done,
                                onImeAction = { viewModel.submitNewPassword() },
                                status = confirmPasswordStatus
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            ForgotPasswordPrimaryButton(
                                label = "Update password",
                                isLoading = isLoading,
                                enabled = !isLoading,
                                onClick = viewModel::submitNewPassword
                            )

                            ForgotMessages(errorMessage = errorMessage, infoMessage = null)
                        }
                    }
                }

                // Footer: kembali ke Sign In
                if (!isCompleted) {
                    Spacer(modifier = Modifier.height(32.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Remember your password?",
                                style = TextStyle(
                                    fontFamily = ForgotPlusJakartaSans,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.25.sp,
                                    letterSpacing = 0.sp,
                                    color = ColorSlate400,
                                    platformStyle = forgotPlatformStyle,
                                    lineHeightStyle = forgotLineHeightStyle
                                )
                            )

                            Spacer(modifier = Modifier.width(4.dp))

                            Text(
                                text = "Sign in",
                                style = TextStyle(
                                    fontFamily = ForgotPlusJakartaSans,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    lineHeight = 20.25.sp,
                                    letterSpacing = 0.sp,
                                    color = Color.White,
                                    platformStyle = forgotPlatformStyle,
                                    lineHeightStyle = forgotLineHeightStyle
                                ),
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onBackToSignIn
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForgotMessages(errorMessage: String?, infoMessage: String?) {
    if (!errorMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = errorMessage,
            style = TextStyle(
                fontFamily = ForgotPlusJakartaSans,
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                lineHeight = 18.75.sp,
                color = ForgotErrorColor,
                textAlign = TextAlign.Center,
                platformStyle = forgotPlatformStyle,
                lineHeightStyle = forgotLineHeightStyle
            )
        )
    } else if (!infoMessage.isNullOrBlank()) {
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = infoMessage,
            style = TextStyle(
                fontFamily = ForgotPlusJakartaSans,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = ColorSlate500,
                textAlign = TextAlign.Center,
                platformStyle = forgotPlatformStyle,
                lineHeightStyle = forgotLineHeightStyle
            )
        )
    }
}

/**
 * Tombol utama merah, sama seperti tombol "Sign In" pada layar login.
 */
@Composable
private fun ForgotPasswordPrimaryButton(
    label: String,
    isLoading: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(
                color = when {
                    isLoading -> ColorCinemaAccent
                    !enabled -> ColorCinemaAccent.copy(alpha = 0.55f)
                    isPressed -> ColorCinemaAccentHover
                    else -> ColorCinemaAccent
                },
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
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
                text = label,
                style = TextStyle(
                    fontFamily = ForgotPlusJakartaSans,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.5.sp,
                    lineHeight = 23.25.sp,
                    letterSpacing = 0.sp,
                    color = Color.White,
                    platformStyle = forgotPlatformStyle,
                    lineHeightStyle = forgotLineHeightStyle
                )
            )
        }
    }
}
