package com.example.filmversefe.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.api.CustomListFilmDto
import com.example.filmversefe.data.api.ReviewCommentDto
import com.example.filmversefe.ui.components.FilmverseAddFab
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.components.SmartPoster

import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.ListDetailUiState
import com.example.filmversefe.ui.viewmodel.ListDetailViewModel
import com.example.filmversefe.ui.viewmodel.MyListsViewModel
import java.text.NumberFormat
import java.util.Locale

private val ListBg = Color(0xFF0A0E17)
private val ListCardBg = Color(0xFF0A0E17)
private val ListBorder = Color(0xFF232A32)
private val ListDividerColor = Color(0xFF232A32).copy(alpha = 0.6f)
private val ListMuted = Color(0xFF8FA0AB)
private val ListTitleColor = Color.White.copy(alpha = 0.95f)
private val ListCountColor = Color(0xFF8FA0AB)

// Warna khusus halaman detail list (mengikuti referensi HTML)
private val DetailDescGray = Color(0xFF94A3B8)
private val DetailCountGray = Color(0xFFCBD5E1)
private val DetailBadgeBg = Color(0xFF2C3440)
private val DetailBadgeBorder = Color(0xFF475569).copy(alpha = 0.6f)
private val DetailPosterBg = Color(0xFF0A0E17)
private val DetailPosterBorder = Color(0xFF334155).copy(alpha = 0.4f)

private fun filmCountLabel(count: Int): String = if (count == 1) "1 film" else "$count films"

private fun formatLikeCount(count: Int): String =
    NumberFormat.getIntegerInstance(Locale.US).format(count)

/** Top bar mengikuti persis gaya screen My Tickets. */
@Composable
fun ListTopBar(
    title: String,
    onBack: () -> Unit,
    applyStatusInset: Boolean = true,
    below: @Composable () -> Unit = {},
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FilmverseMidnightBlack)
            // Screen di dalam MainScreen sudah mendapat inset dari Scaffold,
            // jadi statusBarsPadding hanya dipakai saat host belum memberinya.
            .then(if (applyStatusInset) Modifier.statusBarsPadding() else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.align(Alignment.CenterStart)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = FilmverseOffWhite
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 0.2.sp,
                    color = FilmverseLightGray,
                    textAlign = TextAlign.Center
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 56.dp)
            )
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                verticalAlignment = Alignment.CenterVertically,
                content = actions
            )
        }

        // Konten tambahan (mis. baris tab) yang menyatu dengan top bar di atas
        // satu garis pemisah.
        below()

        HorizontalDivider(
            color = FilmverseBorder.copy(alpha = 0.5f),
            thickness = 0.5.dp
        )
    }
}

// =====================================================================
// SCREEN 1 — My List
// =====================================================================

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyListsScreen(
    viewModel: MyListsViewModel,
    onBack: () -> Unit,
    onListClick: (Int) -> Unit = {},
    onCreateList: () -> Unit = {},
    applyStatusInset: Boolean = true
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(Unit) { viewModel.load() }

    // Muat ulang setiap layar aktif lagi (mis. kembali dari editor list).
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                viewModel.load()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ListBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ListTopBar(
                title = "My List",
                onBack = onBack,
                applyStatusInset = applyStatusInset
            )

            when {
                state.isLoading -> ListScreenSkeleton()

                state.error != null && state.lists.isEmpty() -> ListErrorState(
                    message = state.error ?: "Could not load lists.",
                    onRetry = { viewModel.load() }
                )

                state.lists.isEmpty() -> ListEmptyState(
                    icon = true,
                    text = "No lists yet. Tap + to create one."
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 104.dp)
                ) {
                    items(state.lists, key = { it.id }) { list ->
                        MyListRow(
                            list = list,
                            onClick = { onListClick(list.id) },
                            onLongClick = { viewModel.deleteList(list.id) }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(
                            color = ListDividerColor,
                            thickness = 1.dp
                        )
                    }
                }
            }
        }

        FilmverseAddFab(
            onClick = onCreateList,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 24.dp)
        )
    }

}
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MyListRow(
    list: CustomListDto,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(top = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = list.name,
                color = ListTitleColor,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.4).sp,
                lineHeight = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = filmCountLabel(list.filmCount),
                color = ListCountColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.3.sp,
                lineHeight = 12.sp,
                modifier = Modifier.padding(start = 12.dp)
            )
        }

        PosterStrip(films = list.films)

        if (!list.description.isNullOrBlank()) {
            Text(
                text = list.description,
                color = ListMuted,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                letterSpacing = (-0.32).sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp)
            )
        }
    }
}

/** Strip poster horizontal (semua film), tinggi tetap seperti referensi. */
@Composable
private fun PosterStrip(films: List<CustomListFilmDto>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(8.dp))
            .border(1.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(8.dp))
            .background(ListCardBg)
    ) {
        if (films.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(63.dp)
                    .background(ListCardBg)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(rememberScrollState())
            ) {
                films.forEach { film ->
                    SmartPoster(
                        posterUrl = film.posterUrl,
                        contentDescription = film.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(63.dp)
                            .fillMaxHeight()
                            .background(ListCardBg)
                    )
                }
            }
        }
    }
}

// =====================================================================
// SCREEN 2 — Detail List
// =====================================================================

@Composable
fun ListDetailScreen(
    listId: Int,
    viewModel: ListDetailViewModel,
    onBack: () -> Unit,
    onEdit: (Int) -> Unit = {},
    onDeleted: () -> Unit = {},
    onFilmClick: (String) -> Unit = {},
    onReport: () -> Unit = {},
    applyStatusInset: Boolean = true
) {
    val state by viewModel.state.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    // Tab di bawah top bar: 0 = Details, 1 = Comment
    var selectedTab by remember { mutableIntStateOf(0) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }

    LaunchedEffect(listId) { viewModel.load(listId) }

    val detailLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(detailLifecycleOwner) {
        val observer = object : androidx.lifecycle.DefaultLifecycleObserver {
            override fun onResume(owner: androidx.lifecycle.LifecycleOwner) {
                viewModel.load(listId, force = true)
            }
        }
        detailLifecycleOwner.lifecycle.addObserver(observer)
        onDispose { detailLifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(state.message) {
        state.message?.let {
            android.widget.Toast.makeText(context, it, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 1) viewModel.loadComments(listId)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ListBg)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val list = state.list
            ListTopBar(
                title = "List",
                onBack = onBack,
                applyStatusInset = applyStatusInset,
                below = {
                    // Tab Details / Comment digabung ke dalam top bar.
                    ListTabRow(
                        selectedTab = selectedTab,
                        commentCount = state.list?.commentsCount ?: 0,
                        onSelect = { index ->
                            selectedTab = index
                            if (index == 1) viewModel.loadComments(listId)
                        },
                        // Garis pemisah sudah disediakan oleh ListTopBar.
                        showDivider = false
                    )
                }
            ) {
                if (list != null) {
                    if (list.isOwner) {
                        IconButton(onClick = { onEdit(list.id) }) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit list",
                                tint = FilmverseOffWhite,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(onClick = { viewModel.deleteList(onDeleted) }) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Delete list",
                                tint = FilmverseCrimsonRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Menu titik tiga hanya untuk list milik orang lain.
                    // List sendiri cukup ikon edit + delete di atas.
                    if (!list.isOwner) {
                        IconButton(onClick = { showOverflowMenu = true }) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "More options",
                                tint = FilmverseOffWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }


            // Bottom sheet menu titik tiga (gaya sama dengan More Options film)
            val detailSheetList = state.list
            if (showOverflowMenu && detailSheetList != null) {
                ListOptionsSheet(
                    listName = detailSheetList.name,
                    ownerName = detailSheetList.ownerName ?: "FilmVerse User",
                    canReport = !detailSheetList.isOwner,
                    onDismiss = { showOverflowMenu = false },
                    onAddComment = {
                        showOverflowMenu = false
                        selectedTab = 1
                        viewModel.loadComments(detailSheetList.id)
                    },
                    onShare = {
                        showOverflowMenu = false
                        val shareText = buildString {
                            append(detailSheetList.name)
                            append(" · ")
                            append(detailSheetList.filmCount)
                            append(if (detailSheetList.filmCount == 1) " film" else " films")
                            append("\nA list by ")
                            append(detailSheetList.ownerName ?: "FilmVerse User")
                            append("\nfilmverse://list/")
                            append(detailSheetList.id)
                        }
                        val shareIntent = android.content.Intent(
                            android.content.Intent.ACTION_SEND
                        ).apply {
                            type = "text/plain"
                            putExtra(android.content.Intent.EXTRA_TEXT, shareText)
                        }
                        context.startActivity(
                            android.content.Intent.createChooser(shareIntent, "Share list")
                        )
                    },
                    onReport = {
                        showOverflowMenu = false
                        showReportDialog = true
                    }
                )
            }

            if (showReportDialog) {
                val reportRepository = remember {
                    com.example.filmversefe.data.repository.AccountRepository()
                }
                com.example.filmversefe.ui.components.ReportReasonDialog(
                    title = "Report list",
                    reasons = remember {
                        listOf(
                            "List contains offensive or adult content",
                            "List contains hateful or discriminatory material",
                            "List promotes piracy or illegal activity",
                            "List is spam or advertising",
                            "List is impersonating someone else",
                            "Other"
                        )
                    },
                    onDismiss = { showReportDialog = false },
                    onSubmit = { reason -> reportRepository.reportList(listId, reason) }
                )
            }

            if (selectedTab == 1) {
                ListCommentsSection(
                    state = state,
                    onSend = { text -> viewModel.addComment(listId, text) },
                    onDelete = { commentId -> viewModel.deleteComment(listId, commentId) },
                    onRetry = { viewModel.loadComments(listId, force = true) }
                )
            } else {
            when {
                state.isLoading -> ListDetailSkeleton()

                state.error != null -> ListErrorState(
                    message = state.error ?: "Could not load lists.",
                    onRetry = { viewModel.load(listId, force = true) }
                )

                list != null -> LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        bottom = 48.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ListHeader(
                            list = list,
                            onToggleLike = { viewModel.toggleLike() }
                        )
                    }

                    if (list.films.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Text(
                                text = "No films in this list yet",
                                color = ListMuted,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        }
                    }

                    itemsIndexed(list.films, key = { _, film -> film.titleId }) { index, film ->
                        ListPosterItem(
                            position = index + 1,
                            film = film,
                            onClick = { onFilmClick(film.titleId) }
                        )
                    }
                }
            }
            }
        }
    }

}
@Composable
private fun ListTabRow(
    selectedTab: Int,
    commentCount: Int,
    onSelect: (Int) -> Unit,
    showDivider: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(ListBg)
            .padding(vertical = 4.dp)
    ) {
        listOf("Details" to 0, "Comment" to 1).forEach { (label, index) ->
            val isSelected = selectedTab == index
            // Setiap tab mengambil porsi sama dari lebar layar (2 tab = 50/50).
            // Bila nanti bertambah, pembagiannya otomatis mengikuti jumlah tab
            // dan baris tetap selebar layar.
            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onSelect(index) },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = label,
                        color = if (isSelected) ListTitleColor else ListMuted,
                        fontSize = 14.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        softWrap = false
                    )
                    if (index == 1 && commentCount > 0) {
                        Text(
                            text = "$commentCount",
                            color = if (isSelected) ListTitleColor else ListMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(
                            if (isSelected) FilmverseCrimsonRed else Color.Transparent,
                            RoundedCornerShape(2.dp)
                        )
                )
            }
        }
    }
    if (showDivider) {
        HorizontalDivider(color = ListDividerColor, thickness = 0.5.dp)
    }
}

/**
 * Tab "Comment" pada List Detail: daftar komentar + kolom tambah komentar
 * dengan ikon "+".
 */
@Composable
private fun ListCommentsSection(
    state: ListDetailUiState,
    onSend: (String) -> Unit,
    onDelete: (Int) -> Unit,
    onRetry: () -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(modifier = Modifier.weight(1f)) {
            when {
                state.isLoadingComments && state.comments.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        repeat(5) {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                ShimmerBox(
                                    modifier = Modifier.size(34.dp),
                                    shape = CircleShape
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    ShimmerBox(
                                        modifier = Modifier
                                            .fillMaxWidth(0.4f)
                                            .height(12.dp),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    ShimmerBox(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(12.dp),
                                        shape = RoundedCornerShape(4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                state.commentsError != null && state.comments.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.commentsError ?: "Could not load comments.",
                            color = ListMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Try again",
                            color = FilmverseCrimsonRed,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onRetry)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                state.comments.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No comments yet. Be the first to comment.",
                            color = ListMuted,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp, horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(state.comments, key = { it.id }) { comment ->
                        ListCommentRow(
                            comment = comment,
                            isDeleting = state.deletingCommentId == comment.id,
                            onDelete = { onDelete(comment.id) }
                        )
                    }
                }
            }
        }

        // Kolom tambah komentar: gaya field Sign In / Register + tombol Send
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ListBg)
                .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 26.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.05f))
                        .border(
                            1.dp,
                            Color.White.copy(alpha = if (draft.isNotEmpty()) 0.28f else 0.12f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Box(modifier = Modifier.weight(1f)) {
                        if (draft.isEmpty()) {
                            Text(
                                text = "Write a comment",
                                color = Color(0xFF64748B),
                                fontSize = 14.5.sp
                            )
                        }
                        BasicTextField(
                            value = draft,
                            onValueChange = { draft = it },
                            textStyle = TextStyle(
                                color = FilmverseOffWhite,
                                fontSize = 14.5.sp,
                                lineHeight = 19.sp
                            ),
                            cursorBrush = SolidColor(FilmverseCrimsonRed),
                            maxLines = 4,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .height(56.dp)
                        .width(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            if (draft.isNotBlank() && !state.isSendingComment) FilmverseCrimsonRed
                            else FilmverseCrimsonRed.copy(alpha = 0.35f)
                        )
                        .clickable(enabled = draft.isNotBlank() && !state.isSendingComment) {
                            onSend(draft)
                            draft = ""
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (state.isSendingComment) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = FilmverseOffWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send comment",
                            tint = FilmverseOffWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}
@Composable
private fun ListCommentRow(
    comment: ReviewCommentDto,
    isDeleting: Boolean,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(FilmverseDarkSlateGray),
            contentAlignment = Alignment.Center
        ) {
            val avatar = comment.avatarUrl
            if (!avatar.isNullOrBlank()) {
                AsyncImage(
                    model = ImageLoaderUtils.normalizeUrl(avatar),
                    contentDescription = comment.userName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = comment.userName.take(1).uppercase(),
                    color = FilmverseOffWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = comment.userName,
                    color = FilmverseOffWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = comment.createdAt,
                    color = ListMuted,
                    fontSize = 11.sp
                )
            }
            Text(
                text = comment.comment,
                color = FilmverseOffWhite.copy(alpha = 0.9f),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                modifier = Modifier.padding(top = 3.dp)
            )
        }

        if (comment.isOwn) {
            IconButton(
                onClick = onDelete,
                enabled = !isDeleting,
                modifier = Modifier.size(28.dp)
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = FilmverseCrimsonRed
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete comment",
                        tint = ListMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ListHeader(
    list: CustomListDto,
    onToggleLike: () -> Unit
) {
    var expanded by remember(list.id) { mutableStateOf(false) }
    var isOverflowing by remember(list.id) { mutableStateOf(false) }

    Column(modifier = Modifier.padding(top = 16.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
                    .background(FilmverseSurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                val avatar = list.ownerAvatar
                if (!avatar.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageLoaderUtils.normalizeUrl(avatar),
                        contentDescription = list.ownerName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = list.ownerName?.take(1)?.uppercase() ?: "?",
                        color = FilmverseOffWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Text(
                text = list.ownerName ?: "FilmVerse User",
                color = FilmverseOffWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                letterSpacing = 0.35.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = list.name,
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = (-0.6).sp,
            lineHeight = 30.sp
        )

        if (!list.description.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = list.description,
                color = DetailDescGray,
                fontSize = 14.sp,
                lineHeight = 19.sp,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { result ->
                    if (!expanded) isOverflowing = result.hasVisualOverflow
                }
            )

            if (isOverflowing || expanded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = if (expanded) "Show less" else "Read more",
                            tint = DetailCountGray.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            IconButton(
                onClick = onToggleLike,
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = if (list.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = if (list.isLiked) "Unlike" else "Like",
                    tint = if (list.isLiked) FilmverseCrimsonRed else DetailDescGray,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "${formatLikeCount(list.likesCount)} likes",
                color = DetailCountGray,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun ListPosterItem(
    position: Int,
    film: CustomListFilmDto,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(4.dp))
                .border(1.dp, DetailPosterBorder, RoundedCornerShape(4.dp))
                .background(DetailPosterBg)
                .clickable(onClick = onClick)
        ) {
            SmartPoster(
                posterUrl = film.posterUrl,
                contentDescription = film.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .offset(y = (-10).dp)
                .zIndex(1f)
                .size(20.dp)
                .clip(CircleShape)
                .background(DetailBadgeBg)
                .border(1.dp, DetailBadgeBorder, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = position.toString(),
                color = DetailCountGray,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

// =====================================================================
// Shared states
// =====================================================================

@Composable
private fun ListEmptyState(icon: Boolean, text: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            if (icon) {
                Icon(
                    imageVector = Icons.Default.PlaylistPlay,
                    contentDescription = null,
                    tint = FilmverseOffWhite.copy(alpha = 0.35f),
                    modifier = Modifier.size(44.dp)
                )
            }
            Text(
                text = text,
                color = ListMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun ListErrorState(message: String, onRetry: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            Text(
                text = message,
                color = ListMuted,
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
            TextButton(onClick = onRetry) {
                Text("Try again", color = FilmverseCrimsonRed, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

// =====================================================================
// List publik milik user lain
// =====================================================================

@Composable
fun UserListsScreen(
    userId: String,
    viewModel: com.example.filmversefe.ui.viewmodel.UserListsViewModel,
    onBack: () -> Unit,
    onListClick: (Int) -> Unit = {},
    applyStatusInset: Boolean = true
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(userId) { viewModel.load(userId) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ListBg)
    ) {
        ListTopBar(
            title = "Lists",
            onBack = onBack,
            applyStatusInset = applyStatusInset
        )

        when {
            state.isLoading -> ListScreenSkeleton()

            state.error != null -> ListErrorState(
                message = state.error ?: "Could not load lists.",
                onRetry = { viewModel.load(userId) }
            )

            state.lists.isEmpty() -> ListEmptyState(
                icon = true,
                text = "No public lists yet"
            )

            else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(state.lists, key = { it.id }) { list ->
                    MyListRow(
                        list = list,
                        onClick = { onListClick(list.id) },
                        onLongClick = {}
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(
                        color = ListDividerColor,
                        thickness = 1.dp
                    )
                }
            }
        }
    }
}

@Composable
private fun ListScreenSkeleton() {
    Column(modifier = Modifier.fillMaxSize()) {
        repeat(3) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShimmerBox(
                        modifier = Modifier
                            .width(140.dp)
                            .height(16.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                    ShimmerBox(
                        modifier = Modifier
                            .width(50.dp)
                            .height(12.dp),
                        shape = RoundedCornerShape(4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ShimmerBox(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(96.dp),
                    shape = RoundedCornerShape(8.dp)
                )
            }
        }
    }
}

@Composable
private fun ListDetailSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        ShimmerBox(
            modifier = Modifier
                .width(160.dp)
                .height(28.dp),
            shape = RoundedCornerShape(4.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp),
            shape = RoundedCornerShape(4.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        for (row in 0 until 2) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                repeat(4) {
                    ShimmerBox(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(2f / 3f),
                        shape = RoundedCornerShape(4.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

// =====================================================================
// Bottom sheet menu titik tiga pada Detail List
// Desain & susunan mengikuti MovieOptionsSheet (More Options film),
// isinya sama dengan menu Share / Add to list sebelumnya.
// =====================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListOptionsSheet(
    listName: String,
    ownerName: String,
    canReport: Boolean,
    onDismiss: () -> Unit,
    onAddComment: () -> Unit,
    onShare: () -> Unit,
    onReport: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = FilmverseDarkSlateGray,
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = listName,
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = FilmverseOffWhite,
                    textAlign = TextAlign.Left
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = ownerName,
                    fontSize = 14.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Normal,
                    color = FilmverseLightGray
                )
            }

            Spacer(modifier = Modifier.height(19.dp))
            HorizontalDivider(
                color = FilmverseBorder.copy(alpha = 0.5f),
                thickness = 0.5.dp
            )
            Spacer(modifier = Modifier.height(8.dp))

            ListOptionRow(
                icon = Icons.Outlined.ChatBubbleOutline,
                label = "Add comment",
                onClick = onAddComment
            )
            ListOptionRow(
                icon = Icons.Default.Share,
                label = "Share list",
                onClick = onShare
            )
            if (canReport) {
                ListOptionRow(
                    icon = Icons.Outlined.Flag,
                    label = "Report list",
                    onClick = onReport
                )
            }
        }
    }
}

@Composable
private fun ListOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = FilmverseOffWhite.copy(alpha = 0.8f),
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            fontSize = 15.sp,
            color = FilmverseOffWhite
        )
    }
}