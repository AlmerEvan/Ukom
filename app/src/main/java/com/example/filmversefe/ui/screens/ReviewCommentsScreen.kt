package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.ReviewCommentDto
import com.example.filmversefe.ui.components.ShimmerBox
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseDarkSlateGray
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.ReviewCommentsViewModel

private val CommentMuted = Color(0xFF8C9CA9)
private val CommentBorder = Color(0xFF232B33)

/**
 * Layar komentar sebuah review.
 *
 * - Menampilkan review yang dikomentari (nama + cuplikan teks) di bagian atas.
 * - Daftar komentar di bawahnya.
 * - Menambah komentar lewat ikon "+" pada kolom input di bagian bawah.
 */
@Composable
fun ReviewCommentsScreen(
    reviewId: Int,
    viewModel: ReviewCommentsViewModel,
    onBack: () -> Unit
) {
    var draft by remember { mutableStateOf("") }
    val context = LocalContext.current

    LaunchedEffect(reviewId) {
        viewModel.load(reviewId)
    }

    LaunchedEffect(viewModel.actionMessage) {
        viewModel.actionMessage?.let { message ->
            android.widget.Toast.makeText(context, message, android.widget.Toast.LENGTH_SHORT).show()
            viewModel.clearActionMessage()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FilmverseMidnightBlack)
    ) {
        ListTopBar(title = "Comments", onBack = onBack)

        Box(modifier = Modifier.weight(1f)) {
            when {
                viewModel.isLoading && viewModel.comments.isEmpty() -> CommentsSkeleton()

                viewModel.errorMessage != null && viewModel.comments.isEmpty() -> CommentsError(
                    message = viewModel.errorMessage ?: "Could not load comments.",
                    onRetry = { viewModel.retry() }
                )

                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    item(key = "review_header") {
                        ReviewHeaderCard(
                            ownerName = viewModel.reviewOwner,
                            reviewText = viewModel.reviewText,
                            commentsCount = viewModel.comments.size
                        )
                    }

                    if (viewModel.comments.isEmpty()) {
                        item(key = "empty") {
                            Text(
                                text = "No comments yet. Be the first to comment.",
                                color = CommentMuted,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp)
                            )
                        }
                    }

                    items(viewModel.comments, key = { it.id }) { comment ->
                        CommentRow(
                            comment = comment,
                            isDeleting = viewModel.deletingId == comment.id,
                            onDelete = { viewModel.deleteComment(reviewId, comment.id) }
                        )
                    }
                }
            }
        }

        CommentInputBar(
            value = draft,
            onValueChange = { draft = it },
            isSending = viewModel.isSending,
            onSend = {
                if (draft.isNotBlank()) {
                    viewModel.addComment(reviewId, draft)
                    draft = ""
                }
            }
        )
    }
}

@Composable
private fun ReviewHeaderCard(
    ownerName: String,
    reviewText: String,
    commentsCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Text(
            text = "Review by ${ownerName.ifBlank { "FilmVerse User" }}",
            color = FilmverseOffWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
        if (reviewText.isNotBlank()) {
            Text(
                text = reviewText,
                color = CommentMuted,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
        Text(
            text = if (commentsCount == 1) "1 comment" else "$commentsCount comments",
            color = FilmverseLightGray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
        Box(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .height(1.dp)
                .background(CommentBorder)
        )
    }
}

@Composable
private fun CommentRow(
    comment: ReviewCommentDto,
    isDeleting: Boolean,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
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
                Spacer(modifier = Modifier.size(8.dp))
                Text(
                    text = comment.createdAt,
                    color = CommentMuted,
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
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete comment",
                        tint = CommentMuted,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    isSending: Boolean,
    onSend: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(FilmverseMidnightBlack)
            .navigationBarsPadding()
            .imePadding()
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 26.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Kotak form bergaya Sign In / Register: radius 16dp, bg putih 5%, border tipis
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(
                        1.dp,
                        Color.White.copy(alpha = if (value.isNotEmpty()) 0.28f else 0.12f),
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
                    if (value.isEmpty()) {
                        Text(
                            text = "Write a comment",
                            color = Color(0xFF64748B),
                            fontSize = 14.5.sp
                        )
                    }
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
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

            // Tombol kirim (bukan ikon +): tombol "Send" gaya tombol utama auth
            Box(
                modifier = Modifier
                    .height(56.dp)
                    .width(56.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (value.isNotBlank() && !isSending) FilmverseCrimsonRed
                        else FilmverseCrimsonRed.copy(alpha = 0.35f)
                    )
                    .clickable(enabled = value.isNotBlank() && !isSending, onClick = onSend),
                contentAlignment = Alignment.Center
            ) {
                if (isSending) {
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
@Composable
private fun CommentsSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 16.dp),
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

@Composable
private fun CommentsError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            color = CommentMuted,
            fontSize = 14.sp,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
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
