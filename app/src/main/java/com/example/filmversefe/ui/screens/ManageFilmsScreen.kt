package com.example.filmversefe.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import com.example.filmversefe.ui.components.ShimmerBox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.CinemaOwnerTopBar
import com.example.filmversefe.ui.components.FilmStatusFilterTabs
import com.example.filmversefe.ui.components.FilmSubmissionCard
import com.example.filmversefe.ui.components.FilmverseErrorState
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.owner.FilmSubmissionTab
import com.example.filmversefe.ui.viewmodel.owner.ManageFilmsUiState
import com.example.filmversefe.ui.viewmodel.owner.ManageFilmsViewModel

@Composable
fun ManageFilmsScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToAddFilm: () -> Unit = {},
    viewModel: ManageFilmsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selectedTab by viewModel.selectedTab.collectAsState()
    val tabCounts by viewModel.tabCounts.collectAsState()


    Scaffold(
        containerColor = CinemaOwnerDefaults.BackgroundScreen,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            FloatingActionButton(
                onClick = onNavigateToAddFilm,
                containerColor = FilmverseCrimsonRed,
                contentColor = Color.White,
                shape = CircleShape
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Submit Film")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Bar
            CinemaOwnerTopBar(
                title = "Films in Cinema",
                onBack = onNavigateBack,
                actions = {
                    IconButton(onClick = { viewModel.loadSubmissions() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh film list",
                            tint = FilmverseOffWhite,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            // Tabs (Hanya 3 Tab: Approved, Pending, Rejected)
            FilmStatusFilterTabs(
                selectedTab = selectedTab,
                onTabSelected = { viewModel.selectTab(it) },
                counts = tabCounts
            )

            Spacer(Modifier.height(8.dp))

            // Content
            when (val state = uiState) {
                is ManageFilmsUiState.Loading -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        repeat(4) {
                            ShimmerBox(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }
                is ManageFilmsUiState.Error -> {
                    FilmverseErrorState(
                        message = state.message,
                        modifier = Modifier.fillMaxSize(),
                        onRetry = { viewModel.loadSubmissions() }
                    )
                }
                is ManageFilmsUiState.Empty -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Filled.Movie,
                                contentDescription = null,
                                tint = FilmverseLightGray,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No films in this category yet.",
                                color = FilmverseLightGray,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                is ManageFilmsUiState.Success -> {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(state.items, key = { it.id }) { item ->
                            FilmSubmissionCard(
                                item = item,
                                onRequestRemoval = { viewModel.requestRemoval(item.id) }
                            )
                        }
                    }
                }
            }
        }
    }

}
