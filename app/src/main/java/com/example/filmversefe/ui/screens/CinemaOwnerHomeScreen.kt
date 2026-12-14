package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.filmversefe.data.api.OwnerCinemaDto
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.AuthRepository
import com.example.filmversefe.ui.components.CinemaMenuItemData
import com.example.filmversefe.ui.components.CinemaOwnerDefaults
import com.example.filmversefe.ui.components.MenuInfoIcon
import com.example.filmversefe.ui.components.MenuSalesReportIcon
import com.example.filmversefe.ui.components.MenuShowtimesIcon
import com.example.filmversefe.ui.components.MenuStudiosIcon
import com.example.filmversefe.ui.components.MenuSubmissionsIcon
import com.example.filmversefe.ui.components.OperationalMenuSection
import com.example.filmversefe.ui.components.PartnershipStatusCard
import com.example.filmversefe.ui.components.PartnershipStatusData
import com.example.filmversefe.ui.theme.FilmverseLightGray
import com.example.filmversefe.ui.theme.PlusJakartaSans

@Composable
fun CinemaOwnerHomeScreen(
    authRepository: AuthRepository,
    userPreferences: UserPreferences,
    onNavigateToCinemaInfo: () -> Unit = {},
    onNavigateToManageStudios: () -> Unit = {},
    onNavigateToManageShowtimes: () -> Unit = {},
    onNavigateToSalesReport: () -> Unit = {},
    onNavigateToManageFilms: () -> Unit = {},
    onLogout: () -> Unit
) {
    var cinemaDetails by remember { mutableStateOf<OwnerCinemaDto?>(null) }

    LaunchedEffect(Unit) {
        try {
            val api = RetrofitClient.getCinemaOwnerApiService()
            val response = api.getCinema()
            if (response.isSuccessful && response.body() != null) {
                val result = response.body()!!
                cinemaDetails = result
                if (result.name.isNotBlank()) {
                    userPreferences.cinemaName = result.name
                }
            }
        } catch (_: Exception) {
            // Gunakan data tersimpan jika offline atau token belum ready
        }
    }

    val displayCinemaName = cinemaDetails?.name
        ?: userPreferences.cinemaName
        ?: "Ciplaz Sidoarjo XXI"

    val displayCity = cinemaDetails?.city ?: "Sidoarjo"
    val displayAddress = cinemaDetails?.address ?: ""
    val studioCount = cinemaDetails?.studioCount ?: 3

    val fullAddress = remember(cinemaDetails, displayAddress, displayCity) {
        if (cinemaDetails != null && cinemaDetails!!.address.isNotBlank()) {
            "${cinemaDetails!!.address}, ${cinemaDetails!!.city}"
        } else {
            "City Plaza Sidoarjo, Lantai 2, Jl. Diponegoro No. 2, Sidokumpul, Sidoarjo, Sidoarjo"
        }
    }

    val partnershipData = remember(displayCinemaName, fullAddress, studioCount, userPreferences.username) {
        PartnershipStatusData(
            cinemaName = if (displayCinemaName.isNotBlank() && displayCinemaName != "Your Cinema" && displayCinemaName != "Bioskop Anda") displayCinemaName else "Ciplaz Sidoarjo XXI",
            address = fullAddress,
            studioCount = if (studioCount > 0) studioCount else 3,
            ownerName = userPreferences.username?.takeIf { it.isNotBlank() } ?: "Owner Ciplaz XXI",
            isActive = true
        )
    }

    val menuItems = remember(
        onNavigateToCinemaInfo,
        onNavigateToManageShowtimes,
        onNavigateToManageStudios,
        onNavigateToSalesReport,
        onNavigateToManageFilms
    ) {
        listOf(
            CinemaMenuItemData(
                id = "info",
                title = "Cinema Info",
                description = "Manage address, contact, and general cinema facilities",
                badgeText = "Profile",
                icon = MenuInfoIcon,
                onClick = onNavigateToCinemaInfo
            ),
            CinemaMenuItemData(
                id = "showtimes",
                title = "Showtimes",
                description = "Manage movie showtimes, studios, and ticket pricing",
                badgeText = "Showtimes",
                icon = MenuShowtimesIcon,
                onClick = onNavigateToManageShowtimes
            ),
            CinemaMenuItemData(
                id = "studios",
                title = "Manage Studios",
                description = "Add cinema studios, seating capacity, and studio layout",
                badgeText = "Studios",
                icon = MenuStudiosIcon,
                onClick = onNavigateToManageStudios
            ),
            CinemaMenuItemData(
                id = "sales",
                title = "Sales Report",
                description = "Monitor seat occupancy statistics and ticket sales revenue",
                badgeText = "Sales Report",
                icon = MenuSalesReportIcon,
                onClick = onNavigateToSalesReport
            ),
            CinemaMenuItemData(
                id = "films",
                title = "Films in Cinema",
                description = "Submit movies to appear on FilmVerse's In Cinema page",
                badgeText = "Submissions",
                icon = MenuSubmissionsIcon,
                onClick = onNavigateToManageFilms
            )
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CinemaOwnerDefaults.BackgroundScreen)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = CinemaOwnerDefaults.MaxContentWidth)
                .verticalScroll(rememberScrollState())
                .padding(CinemaOwnerDefaults.ScreenPadding),
            verticalArrangement = Arrangement.spacedBy(CinemaOwnerDefaults.ContentSpacing)
        ) {
            // Header: Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cinema Owner",
                    style = TextStyle(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        letterSpacing = (-0.5).sp,
                        color = Color.White
                    )
                )
                IconButton(
                    onClick = {
                        authRepository.logout()
                        onLogout()
                    }
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = "Logout",
                        tint = FilmverseLightGray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // A. PartnershipStatusCard
            PartnershipStatusCard(data = partnershipData)

            // B. OperationalMenuSection
            OperationalMenuSection(items = menuItems)

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
