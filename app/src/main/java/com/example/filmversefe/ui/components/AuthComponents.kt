package com.example.filmversefe.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.R
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseOffWhite

/**
 * Komponen UI bersama untuk halaman autentikasi (Login, Register, OTP).
 *
 * Semua komponen memakai warna dari tema gelap FILMVERSE sehingga ketiga
 * halaman terlihat konsisten.
 */

/**
 * Input teks dengan label, ikon, dan placeholder.
 */
/**
 * Status validasi sebuah field form.
 *
 * - [None] : field masih kosong, belum ada tanda apa pun.
 * - [Valid] : isi field sudah sesuai aturan (tanda centang hijau).
 * - [Invalid] : isi field belum sesuai aturan (tanda silang merah).
 */
enum class FieldStatus { None, Valid, Invalid }

/**
 * Menentukan status field dari isinya dan hasil validasi.
 */
fun statusOf(value: String, isValid: Boolean): FieldStatus = when {
    value.isBlank() -> FieldStatus.None
    isValid -> FieldStatus.Valid
    else -> FieldStatus.Invalid
}

/** Ikon tanda di dalam kotak form: centang hijau atau silang merah. */
@Composable
fun FieldStatusIcon(status: FieldStatus, modifier: Modifier = Modifier) {
    when (status) {
        FieldStatus.None -> Unit
        FieldStatus.Valid -> Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = "Valid",
            tint = Color(0xFF4ADE80),
            modifier = modifier.size(18.dp)
        )
        FieldStatus.Invalid -> Icon(
            imageVector = Icons.Filled.Cancel,
            contentDescription = "Not valid yet",
            tint = Color(0xFFFF6B6B),
            modifier = modifier.size(18.dp)
        )
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {},
    isError: Boolean = false,
    status: FieldStatus = FieldStatus.None
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val isPassword = keyboardType == KeyboardType.Password

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = if (isError) Color(0xFFFF6B6B) else Color(0x80FFFFFF),
            letterSpacing = 2.5.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .background(Color(0x0DFFFFFF), RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = if (isError) Color(0xFFFF6B6B) else Color(0x0DFFFFFF),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0x66FFFFFF),
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = LocalTextStyle.current.copy(
                        color = FilmverseOffWhite,
                        fontSize = 16.sp
                    ),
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
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    decorationBox = { innerTextField ->
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                color = Color(0x40FFFFFF),
                                fontSize = 16.sp
                            )
                        }
                        innerTextField()
                    }
                )

                if (status != FieldStatus.None) {
                    Spacer(modifier = Modifier.width(8.dp))
                    FieldStatusIcon(status = status)
                }

                if (isPassword) {
                    IconButton(
                        onClick = { passwordVisible = !passwordVisible },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = if (passwordVisible) "Hide password" else "Show password",
                            tint = Color(0x66FFFFFF),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Pemisah "atau" dengan garis di kedua sisi.
 */
@Composable
fun AuthDivider(
    modifier: Modifier = Modifier,
    text: String = "or"
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0x0DFFFFFF))
        )
        Text(
            text = text,
            fontSize = 12.sp,
            color = Color(0x80FFFFFF),
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(Color(0x0DFFFFFF))
        )
    }
}

/**
 * Tombol utama (filled) dengan loading state.
 */
@Composable
fun AuthPrimaryButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFE50914),
            contentColor = Color.White,
            disabledContainerColor = Color(0xFFE50914),
            disabledContentColor = Color.White
        )
    ) {
        Row( // DIUBAH
            horizontalArrangement = Arrangement.Center, // DIUBAH
            verticalAlignment = Alignment.CenterVertically // DIUBAH
        ) {
            if (isLoading) { // DIUBAH
                ButtonLoadingSpinner() // BARU: spinner putih 16dp berputar di kiri teks
                Spacer(modifier = Modifier.width(8.dp)) // BARU: jarak 8dp antara spinner dan teks
            }
            Text( // DIUBAH: teks statis tanpa animasi titik-titik dan warna tidak berubah
                text = text,
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/**
 * Tombol "Lanjutkan dengan Google".
 *
 * Login Google masih disimulasikan (belum ada Google Sign-In SDK),
 * ikon Google memakai warna aslinya (tidak di-tint).
 */
@Composable
fun GoogleSignInButton(
    text: String,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = FilmverseOffWhite,
            disabledContainerColor = Color.Transparent,
            disabledContentColor = FilmverseOffWhite
        ),
        border = BorderStroke(1.dp, FilmverseOffWhite.copy(alpha = 0.2f))
    ) {
        Row( // DIUBAH
            horizontalArrangement = Arrangement.Center, // DIUBAH
            verticalAlignment = Alignment.CenterVertically // DIUBAH
        ) {
            if (isLoading) { // DIUBAH
                ButtonLoadingSpinner() // BARU: spinner putih 16dp berputar di kiri teks
                Spacer(modifier = Modifier.width(8.dp)) // BARU: jarak 8dp antara spinner dan teks
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google",
                    // Color.Unspecified = jangan tint, biarkan warna asli ikon
                    tint = Color.Unspecified,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text( // DIUBAH: teks statis label normal tanpa animasi "Connecting..."
                text = text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = FilmverseOffWhite
            )
        }
    }
}

/**
 * Pesan error (merah) di bawah form.
 */
@Composable
fun AuthErrorMessage(
    message: String?,
    modifier: Modifier = Modifier
) {
    if (message == null) return

    Text(
        text = message,
        fontSize = 12.sp,
        color = Color(0xFFFF6B6B),
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Teks link di bagian bawah (mis. "Belum punya akun? Daftar").
 */
@Composable
fun AuthFooterLink(
    prefix: String,
    action: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = prefix,
            fontSize = 14.sp,
            color = FilmverseLightGray
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = action,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = FilmverseOffWhite,
            modifier = Modifier.clickable(onClick = onActionClick)
        )
    }
}
