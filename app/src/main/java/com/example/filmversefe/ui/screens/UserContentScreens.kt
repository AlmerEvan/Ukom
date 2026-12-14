package com.example.filmversefe.ui.screens

import android.content.Intent
import android.widget.Toast

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.filmversefe.data.api.CustomListDto
import com.example.filmversefe.data.repository.AccountRepository
import com.example.filmversefe.ui.theme.*
import com.example.filmversefe.ui.utils.ImageLoaderUtils
import com.example.filmversefe.ui.viewmodel.MyListsViewModel
import kotlinx.coroutines.launch

// ================== Tambah film ke list (dialog) ==================

@Composable
fun AddToListDialog(
    titleId: String,
    filmTitle: String,
    onDismiss: () -> Unit,
    onAdded: (String) -> Unit
) {
    val repository = remember { AccountRepository() }
    val scope = rememberCoroutineScope()
    var lists by remember { mutableStateOf<List<CustomListDto>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var busyId by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(titleId) {
        repository.myLists()
            .onSuccess { lists = it }
            .onFailure { error = it.message }
        isLoading = false
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = FilmverseDarkSlateGray,
        title = {
            Text(
                text = "Add to list",
                color = AccountValue,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                when {
                    isLoading -> Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = FilmverseCrimsonRed, strokeWidth = 2.dp)
                    }

                    lists.isEmpty() -> Text(
                        text = error ?: "You have no lists yet. Create one in Settings > My Lists.",
                        color = AccountPlaceholder,
                        fontSize = 13.sp
                    )

                    else -> LazyColumn(
                        modifier = Modifier.heightIn(max = 260.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        items(lists, key = { it.id }) { list ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = busyId == null) {
                                        busyId = list.id
                                        scope.launch {
                                            repository.addFilmToList(list.id, titleId)
                                                .onSuccess {
                                                    onAdded(list.name)
                                                    onDismiss()
                                                }
                                                .onFailure {
                                                    error = it.message
                                                    busyId = null
                                                }
                                        }
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = list.name,
                                    color = AccountValue,
                                    fontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                                if (busyId == list.id) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = FilmverseCrimsonRed
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add to list",
                                        tint = FilmverseCrimsonRed,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = AccountLabel)
            }
        }
    )
}
