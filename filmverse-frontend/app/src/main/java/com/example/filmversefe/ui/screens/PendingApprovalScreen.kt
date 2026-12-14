package com.example.filmversefe.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.AuthRepository
import com.example.filmversefe.data.repository.AuthResult
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import kotlinx.coroutines.launch

// Palet tombol, sama seperti tombol Register / Register with Google
private val PendingBtnSecondaryBg = Color(0xFF101522)
private val PendingBtnSecondaryBorder = Color(0xFF2A364F)
private val PendingBtnSecondaryText = Color(0xFFE2E8F0)
private val PendingBtnAccentPressed = Color(0xFFC10710)

@Composable
fun PendingApprovalScreen(
    authRepository: AuthRepository,
    userPreferences: UserPreferences,
    onApproved: () -> Unit,
    onRejected: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isChecking by remember { mutableStateOf(false) }

    fun checkStatus() {
        if (isChecking) return
        coroutineScope.launch {
            isChecking = true
            when (val result = authRepository.checkApplicationStatus()) {
                is AuthResult.Success -> {
                    val user = result.user
                    if (user.isActive || user.applicationStatus == "approved") {
                        Toast.makeText(context, "Congratulations! Your cinema application has been approved.", Toast.LENGTH_SHORT).show()
                        onApproved()
                    } else if (user.applicationStatus == "rejected") {
                        Toast.makeText(context, "Your application was rejected by admin.", Toast.LENGTH_SHORT).show()
                        onRejected()
                    } else {
                        Toast.makeText(context, "Status is still under review (Pending).", Toast.LENGTH_SHORT).show()
                    }
                }
                is AuthResult.Failure -> {
                    Toast.makeText(context, result.message, Toast.LENGTH_SHORT).show()
                }
                else -> {}
            }
            isChecking = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Badge ikon amber
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(Color(0x26F59E0B)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF59E0B)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Pending Approval",
                        tint = FilmverseMidnightBlack,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Application Under Review",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = FilmverseOffWhite,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Card status (tanpa nama bioskop)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(FilmverseDarkSlateGray)
                    .border(1.dp, Color(0xFF2A3142), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        // Chip status PENDING
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0x33F59E0B))
                                .border(1.dp, Color(0x66F59E0B), RoundedCornerShape(50))
                                .padding(horizontal = 10.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "Pending",
                                fontSize = 10.sp,
                                lineHeight = 14.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.2.sp,
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color(0x1AFFFFFF)))
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Owner Account: ${userPreferences.email ?: "-"}",
                        fontSize = 12.sp,
                        color = FilmverseLightGray
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Notifications will be sent to this email once the admin has reviewed your application.",
                        fontSize = 11.sp,
                        color = Color(0x66FFFFFF),
                        lineHeight = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // Tombol utama (gaya tombol Register): merah, tanpa ikon
            val checkInteractionSource = remember { MutableInteractionSource() }
            val isCheckPressed by checkInteractionSource.collectIsPressedAsState()
            val checkScale by animateFloatAsState(
                targetValue = if (isCheckPressed && !isChecking) 0.985f else 1f,
                label = "checkButtonScale"
            )
            val checkBgColor by animateColorAsState(
                targetValue = if (isCheckPressed && !isChecking) PendingBtnAccentPressed else FilmverseCrimsonRed,
                label = "checkButtonBg"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = checkScale
                        scaleY = checkScale
                    }
                    .background(
                        color = checkBgColor,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(
                        interactionSource = checkInteractionSource,
                        indication = null,
                        enabled = !isChecking,
                        onClick = { checkStatus() }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp,
                            trackColor = Color.Transparent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = "Check Approval Status",
                        fontSize = 15.5.sp,
                        lineHeight = 23.25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tombol sekunder (gaya tombol Register with Google): outline gelap, tanpa ikon
            val logoutInteractionSource = remember { MutableInteractionSource() }
            val isLogoutPressed by logoutInteractionSource.collectIsPressedAsState()
            val logoutScale by animateFloatAsState(
                targetValue = if (isLogoutPressed) 0.985f else 1f,
                label = "logoutButtonScale"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .graphicsLayer {
                        scaleX = logoutScale
                        scaleY = logoutScale
                    }
                    .background(
                        color = PendingBtnSecondaryBg,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = PendingBtnSecondaryBorder.copy(alpha = 0.8f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable(
                        interactionSource = logoutInteractionSource,
                        indication = null
                    ) {
                        authRepository.logout()
                        onLogout()
                    }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Log Out",
                    fontSize = 14.5.sp,
                    lineHeight = 21.75.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PendingBtnSecondaryText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
