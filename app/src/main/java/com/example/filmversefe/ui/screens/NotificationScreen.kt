package com.example.filmversefe.ui.screens

import android.widget.Toast
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.model.NotificationItem
import com.example.filmversefe.ui.components.NotificationListSkeleton
import com.example.filmversefe.ui.theme.FilmverseBorder
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch

/**
 * Screen Notifications (Tab Baru)
 *
 * Desain header menyamakan persis dengan SettingScreen:
 * - Font, ukuran (36.sp), ketebalan (Bold), warna (FilmverseOffWhite), posisi & jarak (top=96dp, bottom=48dp, start=32dp, end=32dp)
 * - Di sisi kanan baris judul: Aksi "Tandai semua dibaca" yang aktif jika ada notifikasi belum dibaca.
 * - Pengelompokan tanggal: Hari ini, Kemarin, Minggu ini, Lebih lama.
 * - Swipe to dismiss dengan snackbar undo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    viewModel: NotificationViewModel,
    onFilmClick: (String) -> Unit = {},
    onUserClick: (String) -> Unit = {},
    onTicketClick: (Long) -> Unit = {},
    onOwnerSaleClick: () -> Unit = {},
    onReviewClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val notifications = viewModel.notifications
    val unreadCount = viewModel.unreadCount
    val isLoading = viewModel.isLoading
    val isRefreshing = viewModel.isRefreshing
    val errorMessage = viewModel.errorMessage

    LaunchedEffect(Unit) {
        viewModel.fetchUnreadCount()
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack),
        containerColor = FilmverseMidnightBlack,
        snackbarHost = {
            SnackbarHost(snackbarHostState) { data ->
                // Bar undo disamakan dengan tema aplikasi (surface gelap + aksi crimson)
                Snackbar(
                    snackbarData = data,
                    shape = RoundedCornerShape(12.dp),
                    containerColor = FilmverseDarkSlateGray,
                    contentColor = FilmverseOffWhite,
                    actionContentColor = FilmverseCrimsonRed,
                    dismissActionContentColor = FilmverseLightGray
                )
            }
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = { viewModel.refresh() },
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FilmverseMidnightBlack)
            ) {
                // ========== LARGE HEADER (posisi sama dengan screen Favorites) ==========
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 56.dp, bottom = 24.dp, start = 32.dp, end = 24.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Notifications",
                        style = MaterialTheme.typography.displayLarge,
                        fontWeight = FontWeight.Bold,
                        fontSize = 36.sp,
                        color = FilmverseOffWhite,
                        letterSpacing = (-1).sp
                    )

                    // Aksi: (icon baca semua) (icon hapus semua)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // 1. Icon Baca Semua
                        val hasUnread = unreadCount > 0
                        val readAllColor = if (hasUnread) Color(0xFF00E054) else Color(0xFF8E8E93)
                        IconButton(
                            onClick = {
                                if (hasUnread) {
                                    viewModel.markAllAsRead()
                                    Toast.makeText(context, "All notifications marked as read", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = "Mark all as read",
                                tint = readAllColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        // 2. Icon Hapus Semua
                        val hasNotifications = notifications.isNotEmpty()
                        val deleteAllColor = if (hasNotifications) FilmverseCrimsonRed else Color(0xFF8E8E93)
                        IconButton(
                            onClick = {
                                if (hasNotifications) {
                                    viewModel.deleteAllNotifications()
                                    Toast.makeText(context, "All notifications deleted", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete all notifications",
                                tint = deleteAllColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                // ========== CONTENT AREA ==========
                when {
                    isLoading -> {
                        NotificationListSkeleton(count = 7)
                    }

                    errorMessage != null && notifications.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = errorMessage,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = FilmverseLightGray,
                                    textAlign = TextAlign.Center
                                )

                                Button(
                                    onClick = { viewModel.refresh() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = FilmverseCrimsonRed,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(text = "Try again", fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    notifications.isEmpty() -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = null,
                                    tint = FilmverseLightGray.copy(alpha = 0.35f),
                                    modifier = Modifier.size(56.dp)
                                )

                                Text(
                                    text = "No notifications yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FilmverseLightGray,
                                    fontWeight = FontWeight.Light,
                                    letterSpacing = 0.2.sp
                                )
                            }
                        }
                    }

                    else -> {
                        // Grouping: Today, Yesterday, This week, Earlier
                        val groupOrder = listOf("Today", "Yesterday", "This week", "Earlier")
                        val grouped = notifications.groupBy { it.dateGroup }

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentPadding = PaddingValues(bottom = 32.dp)
                        ) {
                            groupOrder.forEach { groupName ->
                                val itemsInGroup = grouped[groupName]
                                if (!itemsInGroup.isNullOrEmpty()) {
                                    item(key = "header_$groupName") {
                                        Text(
                                            text = groupName,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF8E8E93),
                                            letterSpacing = 0.2.sp,
                                            modifier = Modifier.padding(
                                                start = 32.dp,
                                                end = 32.dp,
                                                top = 16.dp,
                                                bottom = 8.dp
                                            )
                                        )
                                    }

                                    items(
                                        items = itemsInGroup,
                                        key = { it.id }
                                    ) { notification ->
                                        SwipeableNotificationItem(
                                            item = notification,
                                            onDismiss = {
                                                viewModel.deleteNotification(notification)
                                                scope.launch {
                                                    val result = snackbarHostState.showSnackbar(
                                                        message = "Notification deleted",
                                                        actionLabel = "Undo",
                                                        duration = SnackbarDuration.Short
                                                    )
                                                    if (result == SnackbarResult.ActionPerformed) {
                                                        viewModel.undoDelete()
                                                    }
                                                }
                                            },
                                            onClick = {
                                                if (!notification.isRead) {
                                                    viewModel.markAsRead(notification.id)
                                                }
                                                handleNotificationClick(
                                                    notification = notification,
                                                    context = context,
                                                    onFilmClick = onFilmClick,
                                                    onUserClick = onUserClick,
                                                    onTicketClick = onTicketClick,
                                                    onOwnerSaleClick = onOwnerSaleClick,
                                                    onReviewClick = onReviewClick
                                                )
                                            }
                                        )

                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 32.dp),
                                            color = FilmverseBorder.copy(alpha = 0.35f),
                                            thickness = 0.5.dp
                                        )
                                    }
                                }
                            }

                            // Load more trigger
                            item {
                                LaunchedEffect(notifications.size) {
                                    viewModel.loadMore()
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Item notifikasi dengan fitur Swipe to Dismiss
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableNotificationItem(
    item: NotificationItem,
    onDismiss: () -> Unit,
    onClick: () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd || value == SwipeToDismissBoxValue.EndToStart) {
                onDismiss()
                true
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            val color by animateColorAsState(
                targetValue = when (dismissState.targetValue) {
                    SwipeToDismissBoxValue.Settled -> Color.Transparent
                    else -> FilmverseCrimsonRed.copy(alpha = 0.85f)
                },
                label = "swipeBackground"
            )
            val alignment = if (dismissState.dismissDirection == SwipeToDismissBoxValue.StartToEnd) {
                Alignment.CenterStart
            } else {
                Alignment.CenterEnd
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color)
                    .padding(horizontal = 32.dp),
                contentAlignment = alignment
            ) {
                // Ikon hapus hanya tampil saat item sedang digeser (tidak ada
                // tombol hapus di dalam isi notifikasi).
                if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Swipe to delete",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    ) {
        NotificationRow(
            item = item,
            onClick = onClick
        )
    }
}

/**
 * Tampilan baris notifikasi
 */
@Composable
private fun NotificationRow(
    item: NotificationItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val rowBackground = if (!item.isRead) Color(0x08FFFFFF) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBackground)
            .clickable(onClick = onClick)
            .padding(horizontal = 32.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // ========== 1. AVATAR / ICON CIRLE (48dp) ==========
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color(0xFF222834)),
            contentAlignment = Alignment.Center
        ) {
            when (item.type) {
                "follow", "review_like", "review_comment" -> {
                    if (!item.actorAvatar.isNullOrBlank()) {
                        AsyncImage(
                            model = ImageLoaderUtils.getImageModel(context, item.actorAvatar),
                            contentDescription = item.actorName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Icon(
                            imageVector = when (item.type) {
                                "review_like" -> Icons.Default.Favorite
                                "review_comment" -> Icons.Outlined.ChatBubbleOutline
                                else -> Icons.Default.Person
                            },
                            contentDescription = null,
                            tint = if (item.type == "review_like") FilmverseCrimsonRed else FilmverseLightGray,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                "ticket_success", "showtime_reminder" -> {
                    Icon(
                        imageVector = Icons.Default.ConfirmationNumber,
                        contentDescription = null,
                        tint = Color(0xFF00E054),
                        modifier = Modifier.size(24.dp)
                    )
                }

                "owner_booking", "refund_approved", "refund_rejected" -> {
                    Icon(
                        imageVector = Icons.Default.MonetizationOn,
                        contentDescription = null,
                        tint = if (item.type == "refund_rejected") FilmverseCrimsonRed else Color(0xFF00E054),
                        modifier = Modifier.size(24.dp)
                    )
                }

                "remind_added", "coming_soon_released" -> {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = Color(0xFF00B4D8),
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Broadcast announcement from the admin panel
                "announcement" -> {
                    Icon(
                        imageVector = Icons.Default.Campaign,
                        contentDescription = "Announcement",
                        tint = FilmverseCrimsonRed,
                        modifier = Modifier.size(24.dp)
                    )
                }

                else -> {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = null,
                        tint = FilmverseLightGray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // ========== 2. TEXT CONTENT ==========
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = FilmverseOffWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )

                // Unread accent dot
                if (!item.isRead) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E054))
                    )
                }
            }

            Text(
                text = item.message,
                fontSize = 13.sp,
                color = FilmverseLightGray,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 17.sp
            )

            Row(
                modifier = Modifier.padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.timeAgo,
                    fontSize = 12.sp,
                    color = Color(0xFF8E8E93)
                )
            }
        }

        // ========== 3. POSTER THUMBNAIL (JIKA ADA FILM TERKAIT) ==========
        if (!item.filmPoster.isNullOrBlank()) {
            Card(
                modifier = Modifier.size(width = 40.dp, height = 58.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(0.5.dp, FilmverseBorder.copy(alpha = 0.6f)),
                colors = CardDefaults.cardColors(containerColor = FilmverseDarkSlateGray)
            ) {
                AsyncImage(
                    model = ImageLoaderUtils.getImageModel(context, item.filmPoster),
                    contentDescription = item.filmTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

/**
 * Handler navigasi saat notifikasi ditekan
 */
private fun handleNotificationClick(
    notification: NotificationItem,
    context: android.content.Context,
    onFilmClick: (String) -> Unit,
    onUserClick: (String) -> Unit,
    onTicketClick: (Long) -> Unit,
    onOwnerSaleClick: () -> Unit = {},
    onReviewClick: (Long) -> Unit = {}
) {
    when (notification.type) {
        "review_comment" -> {
            val reviewId = notification.reviewId
            if (reviewId != null && reviewId > 0) {
                onReviewClick(reviewId)
            } else if (!notification.filmId.isNullOrBlank()) {
                onFilmClick(notification.filmId)
            }
        }

        "owner_booking" -> {
            onOwnerSaleClick()
        }

        "follow" -> {
            val actorId = notification.actorId
            if (!actorId.isNullOrBlank()) {
                onUserClick(actorId)
            } else {
                Toast.makeText(context, "This content is no longer available", Toast.LENGTH_SHORT).show()
            }
        }

        "review_like", "remind_added", "coming_soon_released" -> {
            val filmId = notification.filmId
            if (!filmId.isNullOrBlank()) {
                onFilmClick(filmId)
            } else {
                Toast.makeText(context, "This content is no longer available", Toast.LENGTH_SHORT).show()
            }
        }

        "ticket_success", "showtime_reminder" -> {
            val ticketId = notification.ticketId
            if (ticketId != null) {
                onTicketClick(ticketId)
            } else if (!notification.filmId.isNullOrBlank()) {
                onFilmClick(notification.filmId)
            } else {
                Toast.makeText(context, "This content is no longer available", Toast.LENGTH_SHORT).show()
            }
        }

        else -> {
            if (!notification.filmId.isNullOrBlank()) {
                onFilmClick(notification.filmId)
            } else if (!notification.actorId.isNullOrBlank()) {
                onUserClick(notification.actorId)
            }
        }
    }
}
