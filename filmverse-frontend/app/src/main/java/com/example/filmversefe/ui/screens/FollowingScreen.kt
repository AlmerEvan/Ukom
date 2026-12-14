package com.example.filmversefe.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.model.SocialUser
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.components.SocialReportDialog
import com.example.filmversefe.ui.components.SocialUserListSkeleton
import com.example.filmversefe.ui.components.SocialUserOptionsSheet
import com.example.filmversefe.ui.components.SocialUserRow
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.viewmodel.SocialViewModel

@Composable
fun FollowingScreen(
    viewModel: SocialViewModel,
    targetUserId: String? = null,
    targetUserName: String? = null,
    onBackClick: () -> Unit,
    onNavigateToOtherProfile: (userId: String) -> Unit = {},
    onNavigateToMyProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val userPrefs = remember { UserPreferences(context) }
    val currentUserId = userPrefs.userId

    val followingList = viewModel.followingList
    val isLoading = viewModel.isFollowingLoading
    val errorMessage = viewModel.followingErrorMessage
    val toastMessage = viewModel.toastMessage

    var selectedUserForOptions by remember { mutableStateOf<SocialUser?>(null) }
    var userToReport by remember { mutableStateOf<SocialUser?>(null) }

    LaunchedEffect(targetUserId) {
        viewModel.loadFollowing(targetUserId)
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToastMessage()
        }
    }

    val screenTitle = if (!targetUserName.isNullOrBlank()) {
        "$targetUserName Following"
    } else {
        "Following"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        // Top Bar: identical to WatchedScreen
        Box(
            modifier = Modifier
                .fillMaxWidth()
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
                text = screenTitle,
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
        }

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )

        // Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            when {
                isLoading -> {
                    SocialUserListSkeleton(modifier = Modifier.fillMaxSize())
                }

                errorMessage != null -> {
                    FilmverseErrorState(
                        message = errorMessage,
                        onRetry = { viewModel.loadFollowing(targetUserId) },
                        onBack = onBackClick
                    )
                }

                followingList.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PersonAdd,
                                contentDescription = null,
                                tint = FilmverseOffWhite.copy(alpha = 0.3f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Not following anyone yet",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Normal,
                                color = FilmverseOffWhite.copy(alpha = 0.8f)
                            )
                            Text(
                                text = "People you follow will appear here.",
                                fontSize = 13.sp,
                                color = FilmverseOffWhite.copy(alpha = 0.45f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(followingList, key = { it.id }) { user ->
                            val isSelf = user.isSelf || (currentUserId != null && user.id == currentUserId)
                            val displayUser = if (isSelf) user.copy(isSelf = true) else user

                            SocialUserRow(
                                user = displayUser,
                                onUserClick = {
                                    if (isSelf) {
                                        onNavigateToMyProfile()
                                    } else {
                                        onNavigateToOtherProfile(user.id)
                                    }
                                },
                                onOptionsClick = {
                                    selectedUserForOptions = displayUser
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // 3-dots Popup Bottom Sheet
    selectedUserForOptions?.let { user ->
        SocialUserOptionsSheet(
            user = user,
            onDismiss = { selectedUserForOptions = null },
            onFollowClick = {
                viewModel.toggleFollow(user)
            },
            onBlockClick = {
                val target = user
                selectedUserForOptions = null
                viewModel.blockUser(target.id)
            },
            onReportClick = {
                val target = user
                selectedUserForOptions = null
                userToReport = target
            }
        )
    }

    // Report Dialog
    userToReport?.let { user ->
        SocialReportDialog(
            user = user,
            onReportSubmitted = { reason ->
                viewModel.reportUser(user.id, reason)
                userToReport = null
            },
            onDismiss = { userToReport = null }
        )
    }
}
