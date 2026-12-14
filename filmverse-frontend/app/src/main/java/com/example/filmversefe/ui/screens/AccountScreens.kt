package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Email
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.ui.components.AuthTextField
import com.example.filmversefe.ui.components.statusOf
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.utils.Validators
import com.example.filmversefe.ui.viewmodel.BlockedAccountsViewModel
import com.example.filmversefe.ui.viewmodel.ChangePasswordViewModel
import com.example.filmversefe.ui.viewmodel.DeleteAccountViewModel
import com.example.filmversefe.ui.viewmodel.NotificationPreferencesViewModel

/**
 * Top bar + palette yang dipakai semua halaman pengaturan akun.
 * Warna mengikuti tema FilmVerse (Midnight Black / Dark Slate / Crimson).
 */
val AccountTopBarBg = Color(0xFF0B0F17)
val AccountFieldBg = Color(0xFF14181C)
val AccountBorder = Color(0xFF202830)
val AccountLabel = Color(0xFF6B7B8C)
val AccountValue = Color(0xFFE1E7ED)
val AccountPlaceholder = Color(0xFF5C6975)
val AccountErrorRed = Color(0xFFFF6B6B)

@Composable
fun AccountTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(AccountTopBarBg)
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = AccountValue
            )
        }
        Text(
            text = title,
            color = AccountValue,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun AccountTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next
) {
    var visible by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            color = AccountLabel,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(placeholder, color = AccountPlaceholder, fontSize = 15.sp)
            },
            textStyle = LocalTextStyle.current.copy(
                color = AccountValue,
                fontSize = 15.sp
            ),
            singleLine = true,
            visualTransformation = if (isPassword && !visible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            imageVector = if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (visible) "Hide password" else "Show password",
                            tint = AccountPlaceholder,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
                imeAction = imeAction
            ),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = AccountFieldBg,
                unfocusedContainerColor = AccountFieldBg,
                disabledContainerColor = AccountFieldBg,
                errorContainerColor = AccountFieldBg,
                focusedIndicatorColor = AccountBorder,
                unfocusedIndicatorColor = AccountBorder,
                disabledIndicatorColor = AccountBorder,
                errorIndicatorColor = AccountBorder,
                cursorColor = FilmverseCrimsonRed
            ),
            shape = RoundedCornerShape(12.dp)
        )
    }
}

/**
 * Error text di bawah tombol, gaya sama dengan halaman auth (tanpa kotak).
 */
@Composable
fun AccountErrorText(message: String, modifier: Modifier = Modifier) {
    Text(
        text = message,
        color = AccountErrorRed,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun AccountPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .background(
                color = if (isLoading) FilmverseCrimsonRed
                else if (enabled) FilmverseCrimsonRed
                else FilmverseCrimsonRed.copy(alpha = 0.55f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(enabled = enabled && !isLoading, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (isLoading) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color.White
                )
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        } else {
            Text(
                text = text,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// ================== Ganti password ==================

@Composable
fun ChangePasswordScreen(
    viewModel: ChangePasswordViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var current by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf("") }

    // Akun Google belum punya password → form langsung membuat password baru.
    val context = LocalContext.current
    val hasPassword = remember { UserPreferences(context.applicationContext).hasPassword }

    // Password berhasil diubah: langsung kembali ke layar sebelumnya
    // (Settings), tanpa halaman "Password updated" + tombol Done.
    LaunchedEffect(state.success) {
        if (state.success) {
            // Setelah membuat password, akun Google kini punya password.
            if (!hasPassword) {
                UserPreferences(context.applicationContext).hasPassword = true
            }
            onBack()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        ListTopBar(title = if (hasPassword) "Change Password" else "Set Password", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(Modifier.height(16.dp))

            if (hasPassword) {
                AuthTextField(
                    value = current,
                    onValueChange = {
                        current = it
                        viewModel.clearError()
                    },
                    label = "CURRENT PASSWORD",
                    placeholder = "Enter current password",
                    icon = Icons.Default.Lock,
                    keyboardType = KeyboardType.Password
                )
            }
            AuthTextField(
                value = newPassword,
                onValueChange = {
                    newPassword = it
                    viewModel.clearError()
                },
                label = "NEW PASSWORD",
                placeholder = "At least 6 characters",
                icon = Icons.Default.Lock,
                keyboardType = KeyboardType.Password,
                status = statusOf(newPassword, Validators.isStrongPassword(newPassword))
            )
            AuthTextField(
                value = confirmation,
                onValueChange = {
                    confirmation = it
                    viewModel.clearError()
                },
                label = "CONFIRM NEW PASSWORD",
                placeholder = "Repeat new password",
                icon = Icons.Default.Lock,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                status = statusOf(
                    confirmation,
                    confirmation.isNotEmpty() && confirmation == newPassword
                )
            )

            state.error?.let { AccountErrorText(it) }

            Spacer(Modifier.height(4.dp))
            AccountPrimaryButton(
                text = if (hasPassword) "Save password" else "Create password",
                onClick = { viewModel.submit(current, newPassword, confirmation, hasPassword) },
                isLoading = state.isLoading,
                enabled = (if (hasPassword) current.isNotBlank() else true) &&
                    newPassword.isNotBlank() && confirmation.isNotBlank()
            )
        }
    }
}

// ================== Daftar akun diblokir ==================

@Composable
fun BlockedAccountsScreen(
    viewModel: BlockedAccountsViewModel,
    onBack: () -> Unit,
    onUserClick: (String) -> Unit = {}
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        ListTopBar(title = "Blocked Accounts", onBack = onBack)

        when {
            state.isLoading -> Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = FilmverseCrimsonRed, strokeWidth = 2.dp)
            }

            state.users.isEmpty() -> Text(
                text = state.error ?: "You haven't blocked anyone.",
                color = AccountLabel,
                fontSize = 13.sp,
                modifier = Modifier.padding(24.dp)
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(state.users, key = { it.id }) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onUserClick(user.id) }
                            .padding(horizontal = 24.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        AsyncImage(
                            model = com.example.filmversefe.ui.utils.ImageLoaderUtils.normalizeUrl(user.avatarUrl),
                            contentDescription = user.name,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(FilmverseSurfaceVariant),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                        Text(
                            text = user.name,
                            color = AccountValue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { viewModel.unblock(user.id) },
                            enabled = state.unblockingId != user.id
                        ) {
                            if (state.unblockingId == user.id) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = FilmverseCrimsonRed
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.LockOpen,
                                    contentDescription = "Unblock",
                                    tint = FilmverseCrimsonRed,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ================== Preferensi notifikasi ==================

private val NotificationCategoryLabels = mapOf(
    "follow" to "New followers",
    "review" to "Review likes",
    "reminder" to "Showtime reminders",
    "promo" to "Announcements & promos"
)

@Composable
fun NotificationPreferencesScreen(
    viewModel: NotificationPreferencesViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        AccountTopBar(title = "Notifications", onBack = onBack)

        if (state.isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = FilmverseCrimsonRed, strokeWidth = 2.dp)
            }
            return@Column
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            state.preferences.forEach { pref ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = NotificationCategoryLabels[pref.category] ?: pref.category,
                        color = AccountValue,
                        fontSize = 15.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = pref.enabled,
                        onCheckedChange = { viewModel.toggle(pref.category, it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = FilmverseCrimsonRed,
                            uncheckedThumbColor = FilmverseLightGray,
                            uncheckedTrackColor = FilmverseSurfaceVariant
                        )
                    )
                }
                HorizontalDivider(color = AccountBorder, thickness = 0.5.dp)
            }

            state.error?.let {
                Spacer(Modifier.height(16.dp))
                AccountErrorText(it, Modifier.padding(horizontal = 24.dp))
            }
        }
    }
}

// ================== Hapus akun (dialog) ==================

@Composable
fun DeleteAccountDialog(
    viewModel: DeleteAccountViewModel,
    onDismiss: () -> Unit,
    onDeleted: () -> Unit
) {
    val state by viewModel.state.collectAsState()
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    // Akun Google tidak punya password → konfirmasi dengan mengetik email akun.
    val context = LocalContext.current
    val preferences = remember { UserPreferences(context.applicationContext) }
    val hasPassword = remember { preferences.hasPassword }
    val accountEmail = remember { preferences.email.orEmpty() }

    LaunchedEffect(state.deleted) {
        if (state.deleted) onDeleted()
    }

    AlertDialog(
        onDismissRequest = { if (!state.isLoading) onDismiss() },
        containerColor = FilmverseDarkSlateGray,
        title = {
            Text(
                text = "Delete account?",
                color = AccountValue,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Your reviews, lists and bookings history will be removed from this device and account. This cannot be undone.",
                    color = AccountLabel,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                // Kolom password dengan gaya sama seperti form Sign In
                BasicTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        viewModel.clearError()
                    },
                    singleLine = true,
                    cursorBrush = SolidColor(Color(0xFFF1F5F9)),
                    visualTransformation = if (!hasPassword || showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    textStyle = TextStyle(
                        color = Color(0xFFF1F5F9),
                        fontSize = 14.5.sp,
                        lineHeight = 21.75.sp,
                        letterSpacing = if (!hasPassword || showPassword) 0.sp else 0.7.sp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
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
                                imageVector = if (hasPassword) Icons.Default.Lock else Icons.Default.Email,
                                contentDescription = if (hasPassword) "Password" else "Email",
                                tint = Color(0xFF64748B),
                                modifier = Modifier
                                    .padding(start = 16.dp)
                                    .size(20.dp)
                                    .align(Alignment.CenterStart)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 48.dp, end = 48.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (password.isEmpty()) {
                                    Text(
                                        text = if (hasPassword) "Password" else accountEmail.ifBlank { "Your account email" },
                                        color = Color(0xFF64748B),
                                        fontSize = 14.5.sp,
                                        lineHeight = 21.75.sp
                                    )
                                }
                                innerTextField()
                            }

                            if (hasPassword) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .padding(end = 14.dp)
                                        .size(32.dp)
                                        .clickable {
                                            showPassword = !showPassword
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (showPassword) {
                                            Icons.Default.Visibility
                                        } else {
                                            Icons.Default.VisibilityOff
                                        },
                                        contentDescription = if (showPassword) "Hide password" else "Show password",
                                        tint = Color(0xFF64748B),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                )
                state.error?.let { AccountErrorText(it) }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { viewModel.submit(password, hasPassword) },
                enabled = !state.isLoading && password.isNotBlank()
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = Color.White
                    )
                } else {
                    Text("Delete", color = FilmverseCrimsonRed, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !state.isLoading) {
                Text("Cancel", color = AccountLabel)
            }
        }
    )
}
