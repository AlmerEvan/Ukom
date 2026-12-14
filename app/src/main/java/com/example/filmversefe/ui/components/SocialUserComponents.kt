package com.example.filmversefe.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.ui.theme.*

private val FollowActiveColor = Color(0xFF00E054)
private val ReportActiveColor = Color(0xFFFBBF24)
private val SecondaryText     = Color(0xFF8FA3B8)
private val DividerColor      = Color(0xFF2E3440)

/**
 * Minimalist Row Item untuk Following dan Follower
 * - Avatar bulat dengan border tipis + fallback silhouette
 * - Username berwana FilmverseLightGray (#D1D5DB)
 * - Khusus tombol 3-dots menu (...) di ujung kanan
 */
@Composable
fun SocialUserRow(
    user: SocialUser,
    onUserClick: () -> Unit,
    onOptionsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onUserClick)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Round Avatar with subtle border & silhouette fallback
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(FilmverseDarkSlateGray)
                .border(1.dp, FilmverseBorder.copy(alpha = 0.5f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (!user.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = user.avatarUrl,
                    contentDescription = user.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = "User Avatar",
                    tint = FilmverseOffWhite.copy(alpha = 0.45f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        // User Name
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = user.name.ifBlank { user.username },
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = FilmverseLightGray,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 3-dots (...) Menu Icon on the far right
        IconButton(
            onClick = onOptionsClick,
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Options",
                tint = FilmverseLightGray.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/**
 * 3-dots popup bottom sheet for Social User Actions (sama seperti MovieOptionsSheet)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SocialUserOptionsSheet(
    user: SocialUser,
    onDismiss: () -> Unit,
    onFollowClick: () -> Unit,
    onBlockClick: () -> Unit,
    onReportClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var following by remember(user.isFollowing) { mutableStateOf(user.isFollowing) }
    var blocked by remember { mutableStateOf(false) }
    var reported by remember(user.isReported) { mutableStateOf(user.isReported) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState       = sheetState,
        containerColor   = FilmverseDarkSlateGray,
        tonalElevation   = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            // ── 1. Header (Nama User) ─────────────────────────
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text       = user.name.ifBlank { user.username },
                    fontSize   = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color      = FilmverseOffWhite,
                    textAlign  = TextAlign.Left
                )
            }

            Spacer(modifier = Modifier.height(19.dp))
            HorizontalDivider(color = DividerColor, thickness = 0.5.dp)

            // ── 2. Tiga tombol aksi (Follow, Block, Report) ────
            Spacer(modifier = Modifier.height(27.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Follow / Following
                val followIconColor by animateColorAsState(
                    targetValue   = if (following) FollowActiveColor else SecondaryText,
                    animationSpec = tween(200),
                    label         = "followColor"
                )
                SocialActionButtonColumn(
                    label      = if (following) "Following" else "Follow",
                    labelColor = followIconColor,
                    onClick    = {
                        following = !following
                        onFollowClick()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector        = if (following) Icons.Filled.Check else Icons.Outlined.PersonAdd,
                        contentDescription = if (following) "Following" else "Follow",
                        tint               = followIconColor,
                        modifier           = Modifier.size(34.dp)
                    )
                }

                // Block / Blocked
                val blockIconColor by animateColorAsState(
                    targetValue   = if (blocked) FilmverseCrimsonRed else SecondaryText,
                    animationSpec = tween(200),
                    label         = "blockColor"
                )
                SocialActionButtonColumn(
                    label      = if (blocked) "Blocked" else "Block",
                    labelColor = blockIconColor,
                    onClick    = {
                        blocked = !blocked
                        onBlockClick()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector        = if (blocked) Icons.Filled.Block else Icons.Outlined.Block,
                        contentDescription = if (blocked) "Blocked" else "Block",
                        tint               = blockIconColor,
                        modifier           = Modifier.size(32.dp)
                    )
                }

                // Report / Reported
                val reportIconColor by animateColorAsState(
                    targetValue   = if (reported) ReportActiveColor else SecondaryText,
                    animationSpec = tween(200),
                    label         = "reportColor"
                )
                SocialActionButtonColumn(
                    label      = if (reported) "Reported" else "Report",
                    labelColor = reportIconColor,
                    onClick    = {
                        onReportClick()
                    },
                    modifier   = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector        = if (reported) Icons.Filled.Flag else Icons.Outlined.Flag,
                        contentDescription = if (reported) "Reported" else "Report",
                        tint               = reportIconColor,
                        modifier           = Modifier.size(32.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun SocialActionButtonColumn(
    label     : String,
    labelColor: Color,
    onClick   : () -> Unit,
    modifier  : Modifier = Modifier,
    iconSlot  : @Composable () -> Unit
) {
    Column(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication        = null,
                onClick           = onClick
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier         = Modifier.size(40.dp),
            contentAlignment = Alignment.Center
        ) {
            iconSlot()
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text       = label,
            fontSize   = 12.sp,
            fontWeight = FontWeight.Normal,
            color      = labelColor,
            textAlign  = TextAlign.Center
        )
    }
}

/**
 * Dialog Laporan User (Desain persis Letterboxd / gambar referensi)
 * Pilihan alasan langsung terkirim saat ditekan tanpa tombol send.
 */
@Composable
fun SocialReportDialog(
    user: SocialUser,
    onReportSubmitted: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val reportReasons = listOf(
        "Account exhibits a pattern of posting unwelcome, aggressive or abusive remarks directed at another member",
        "Account exhibits a pattern of posting racist, sexist, homophobic or other discriminatory views (including white nationalist ideologies)",
        "Account is attempting to manipulate film ratings or popularity (by following an excessive number of accounts)",
        "Account has an offensive username, avatar or bio",
        "Account is an impersonation, satire or parody",
        "Account promotes piracy or other illegal activity",
        "Account exhibits a pattern of plagiarism (please include link/s to original content)",
        "Account has attempted to solicit personal information from a member (please include a relevant link)",
        "Account is posting unsolicited links to content, products or services, including for self-promotion",
        "Other"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.93f),
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF222934),
            tonalElevation = 0.dp
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(reportReasons) { reason ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                onReportSubmitted(reason)
                                onDismiss()
                            }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(22.dp)
                                .border(
                                    width = 2.dp,
                                    color = Color(0xFF5E6D82),
                                    shape = CircleShape
                                )
                        )

                        Text(
                            text = reason,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF8FA3B8),
                            lineHeight = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}
