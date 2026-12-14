package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.widget.Toast
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.filmversefe.ui.screens.NotificationScreen
import com.example.filmversefe.ui.screens.OtherUserProfileScreen
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.data.repository.TicketingRepositoryProvider
import com.example.filmversefe.ui.navigation.FilmViewModelFactory
import com.example.filmversefe.ui.navigation.NavigationRoutes
import com.example.filmversefe.ui.navigation.TicketingViewModelFactory
import com.example.filmversefe.ui.theme.FilmverseCrimsonRed
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.FavoriteViewModel
import com.example.filmversefe.ui.viewmodel.HomeViewModel
import com.example.filmversefe.ui.viewmodel.NotificationViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import com.example.filmversefe.ui.viewmodel.SearchInputViewModel
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel
import com.example.filmversefe.ui.viewmodel.WatchedViewModel
import com.example.filmversefe.ui.viewmodel.UserReviewsViewModel
import com.example.filmversefe.ui.viewmodel.SocialViewModel
import com.example.filmversefe.ui.viewmodel.FollowRequestsViewModel
import com.example.filmversefe.ui.viewmodel.ListDetailViewModel
import com.example.filmversefe.ui.viewmodel.ListEditorViewModel
import com.example.filmversefe.ui.viewmodel.UserListsViewModel
import com.example.filmversefe.ui.viewmodel.BlockedAccountsViewModel
import com.example.filmversefe.ui.viewmodel.ChangePasswordViewModel
import com.example.filmversefe.ui.viewmodel.DeleteAccountViewModel
import com.example.filmversefe.ui.viewmodel.MyListsViewModel
import com.example.filmversefe.ui.viewmodel.NotificationPreferencesViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.MyTicketsViewModel
import com.example.filmversefe.ui.screens.ReviewScreen
import com.example.filmversefe.ui.screens.FollowingScreen
import com.example.filmversefe.ui.screens.FollowerScreen


/**
 * Main Screen dengan Bottom Navigation
 *
 * Mengatur navigasi antar Home, Watchlist, Favorites, Profile, dan Search
 *
 * Bottom bar:
 * - Home
 * - Watchlist
 * - Favorites
 * - Profile
 * - Search
 *
 * @param navController Navigator untuk detail screen
 */
@Composable
fun MainScreen(
    navController: NavHostController
) {
    val repository = FilmRepository(RetrofitClient.getApiService())
    val factory = FilmViewModelFactory(repository)

    // Main tab navigation
    val mainNavController = rememberNavController()
    val navBackStackEntry by mainNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route

    // ViewModels untuk badge counts
    val favoriteViewModel: FavoriteViewModel = viewModel(factory = factory)
    val watchlistViewModel: WatchlistViewModel = viewModel(factory = factory)

    val context = LocalContext.current

    // HomeViewModel di-hoist ke level MainScreen agar pilihan tab kategori
    // tetap terjaga saat user membuka halaman detail lalu kembali.
    val homeViewModel: HomeViewModel = viewModel(factory = factory)
    val notificationViewModel: NotificationViewModel = viewModel(factory = factory)
    val unreadNotificationsCount = notificationViewModel.unreadCount

    // Jumlah permintaan follow yang menunggu konfirmasi (profil private)
    val followRequestsViewModel: FollowRequestsViewModel = viewModel()
    var followRequestCount by remember { mutableStateOf(0) }

    // Load counts
    LaunchedEffect(Unit) {
        favoriteViewModel.loadFavorites()
        watchlistViewModel.loadWatchlist()
        notificationViewModel.fetchUnreadCount()
    }

    LaunchedEffect(currentDestination) {
        if (currentDestination == "tab_profile") {
            favoriteViewModel.loadFavorites()
            watchlistViewModel.loadWatchlist()
            followRequestsViewModel.refreshCount { followRequestCount = it }
        }
        notificationViewModel.fetchUnreadCount()
    }

    // Define routes that should show bottom navigation (5 main tabs: Home, Search, Profile, Notifications, Settings)
    val tabRoutes = listOf("tab_home", "tab_search", "tab_profile", "tab_notifications", "tab_settings")
    val shouldShowBottomBar = currentDestination in tabRoutes

    Scaffold(
        modifier = Modifier.background(FilmverseMidnightBlack),
        bottomBar = {
            if (shouldShowBottomBar) {
                NavigationBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    containerColor = FilmverseMidnightBlack,
                    contentColor = FilmverseOffWhite,
                    tonalElevation = 0.dp
                ) {
                    // 1. Home Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_home",
                        onClick = {
                            mainNavController.navigate("tab_home") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentDestination == "tab_home") Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // 2. Search Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_search",
                        onClick = {
                            mainNavController.navigate("tab_search") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentDestination == "tab_search") Icons.Filled.Search else Icons.Outlined.Search,
                                contentDescription = "Search",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // 3. Profile Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_profile",
                        onClick = {
                            mainNavController.navigate("tab_profile") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentDestination == "tab_profile") Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Profile",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // 4. Notifications Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_notifications",
                        onClick = {
                            mainNavController.navigate("tab_notifications") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (unreadNotificationsCount > 0) {
                                        // Chip merah dengan angka putih terang agar mudah terlihat
                                        Badge(
                                            containerColor = FilmverseCrimsonRed,
                                            contentColor = Color.White,
                                            modifier = Modifier.sizeIn(minWidth = 18.dp, minHeight = 18.dp)
                                        ) {
                                            Text(
                                                text = if (unreadNotificationsCount > 9) "9+" else "$unreadNotificationsCount",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (currentDestination == "tab_notifications") Icons.Filled.Notifications else Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // 5. Settings Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_settings",
                        onClick = {
                            mainNavController.navigate("tab_settings") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentDestination == "tab_settings") Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        alwaysShowLabel = false,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FilmverseMidnightBlack)
                .padding(innerPadding)
        ) {
            NavHost(
                navController = mainNavController,
                startDestination = "tab_home",
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
            ) {
            // Home Tab
            composable("tab_home") {
                HomeScreen(
                    viewModel = homeViewModel,
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    },
                    onFavoriteClick = { film ->
                        homeViewModel.toggleFavorite(film)
                    }
                )
            }

            // Watchlist Tab (Tonton Nanti) - SEPARATE from Favorite
            composable("tab_watchlist") {
                val viewModel: com.example.filmversefe.ui.viewmodel.WatchlistViewModel =
                    viewModel(factory = factory)

                com.example.filmversefe.ui.screens.WatchlistScreen(
                    viewModel = viewModel,
                    onBackClick = { mainNavController.popBackStack() },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // Favorite Tab - For liked/loved films
            composable("tab_favorite") {
                val viewModel: FavoriteViewModel = viewModel(factory = factory)

                FavoriteScreen(
                    viewModel = viewModel,
                    onBackClick = { mainNavController.popBackStack() },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // Search Tab
            composable("tab_search") {
                val viewModel: SearchViewModel = viewModel(factory = factory)

                SearchScreen(
                    viewModel = viewModel,
                    onSearchClick = {
                        mainNavController.navigate(NavigationRoutes.SEARCH_INPUT)
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // Profile Tab
            composable("tab_profile") {
                ProfileScreen(
                    favoriteCount = favoriteViewModel.favoriteFilms.size,
                    watchlistCount = watchlistViewModel.watchlistFilms.size,
                    onLoginClick = {
                        // Halaman Login berada di level atas NavHost
                        navController.navigate(NavigationRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onRegisterClick = {
                        navController.navigate(NavigationRoutes.REGISTER) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onEditProfileClick = {
                        mainNavController.navigate("modal_edit_profile")
                    },
                    onSettingsClick = {
                        mainNavController.navigate("tab_settings") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onFavoriteClick = {
                        mainNavController.navigate("tab_favorite")
                    },
                    onWatchlistClick = {
                        mainNavController.navigate("tab_watchlist")
                    },
                    onMyTicketsClick = {
                        mainNavController.navigate("modal_mytickets")
                    },
                    followRequestsCount = followRequestCount,
                    onFollowRequestsClick = {
                        mainNavController.navigate("modal_follow_requests")
                    },
                    onWatchedClick = {
                        mainNavController.navigate(NavigationRoutes.watchedRoute())
                    },
                    onMyListsClick = {
                        mainNavController.navigate("modal_my_lists")
                    },
                    onBlockedAccountsClick = {
                        mainNavController.navigate("modal_blocked_accounts")
                    },
                    onReviewClick = {
                        mainNavController.navigate(NavigationRoutes.reviewRoute())
                    },
                    onFollowingClick = {
                        mainNavController.navigate(NavigationRoutes.followingRoute())
                    },
                    onFollowerClick = {
                        mainNavController.navigate(NavigationRoutes.followerRoute())
                    },
                    onSearchHistoryClick = {
                        mainNavController.navigate("tab_search") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    },
                    onAboutClick = {
                        mainNavController.navigate("modal_about")
                    },
                    onPrivacyClick = {
                        mainNavController.navigate("modal_privacy")
                    },
                    onTermsClick = {
                        mainNavController.navigate("modal_terms")
                    },
                    onFilmClick = { filmId ->
                        navController.navigate("detail/$filmId")
                    },
                    onLogout = {
                        // Sesi sudah dihapus di ProfileScreen,
                        // kembali ke halaman Login & bersihkan back stack
                        navController.navigate(NavigationRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            // ========== LOGIN / REGISTER / OTP ==========
            // Halaman autentikasi berada di level atas NavHost (Navigation.kt)
            // supaya pengguna yang belum login tidak bisa masuk ke aplikasi.

            // Notifications Tab (Dedicated Tab)
            composable("tab_notifications") {
                NotificationScreen(
                    viewModel = notificationViewModel,
                    onFilmClick = { filmId ->
                        navController.navigate("detail/$filmId")
                    },
                    onUserClick = { userId ->
                        mainNavController.navigate(NavigationRoutes.otherProfileRoute(userId))
                    },
                    onTicketClick = { ticketId ->
                        mainNavController.navigate("modal_mytickets")
                    },
                    onOwnerSaleClick = {
                        navController.navigate(NavigationRoutes.SALES_REPORT)
                    },
                    onReviewClick = { reviewId ->
                        navController.navigate(NavigationRoutes.reviewCommentsRoute(reviewId))
                    }
                )
            }

            // Settings Tab (Dedicated Tab)
            // ========== ACCOUNT SETTINGS SUB-PAGES ==========
            composable("modal_change_password") {
                val changePasswordViewModel: ChangePasswordViewModel = viewModel()
                ChangePasswordScreen(
                    viewModel = changePasswordViewModel,
                    onBack = { mainNavController.popBackStack() }
                )
            }

            composable("modal_notification_prefs") {
                val notificationPreferencesViewModel: NotificationPreferencesViewModel = viewModel()
                NotificationPreferencesScreen(
                    viewModel = notificationPreferencesViewModel,
                    onBack = { mainNavController.popBackStack() }
                )
            }

            composable("modal_blocked_accounts") {
                val blockedAccountsViewModel: BlockedAccountsViewModel = viewModel()
                BlockedAccountsScreen(
                    viewModel = blockedAccountsViewModel,
                    onBack = { mainNavController.popBackStack() },
                    onUserClick = { userId ->
                        mainNavController.navigate(NavigationRoutes.otherProfileRoute(userId))
                    }
                )
            }

            composable("modal_my_lists") {
                val myListsViewModel: MyListsViewModel = viewModel()
                MyListsScreen(
                    viewModel = myListsViewModel,
                    onBack = { mainNavController.popBackStack() },
                    onListClick = { listId ->
                        mainNavController.navigate("modal_list_detail/$listId")
                    },
                    onCreateList = {
                        mainNavController.navigate("modal_list_edit")
                    },
                    applyStatusInset = false
                )
            }

            composable(
                route = "modal_list_detail/{listId}",
                arguments = listOf(navArgument("listId") { type = NavType.IntType })
            ) { backStackEntry ->
                val listId = backStackEntry.arguments?.getInt("listId") ?: 0
                val detailViewModel: ListDetailViewModel = viewModel()
                ListDetailScreen(
                    listId = listId,
                    viewModel = detailViewModel,
                    onBack = { mainNavController.popBackStack() },
                    onEdit = { id ->
                        mainNavController.navigate("modal_list_edit?listId=$id")
                    },
                    onDeleted = { mainNavController.popBackStack() },
                    onFilmClick = { filmId -> navController.navigate("detail/$filmId") },
                    onReport = {
                        Toast.makeText(
                            context,
                            "Terima kasih, laporan list akan ditinjau.",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    applyStatusInset = false
                )
            }

            composable(
                route = "modal_list_edit?listId={listId}",
                arguments = listOf(
                    navArgument("listId") {
                        type = NavType.IntType
                        defaultValue = -1
                    }
                )
            ) { backStackEntry ->
                val rawId = backStackEntry.arguments?.getInt("listId") ?: -1
                val editorViewModel: ListEditorViewModel = viewModel()
                ListEditorScreen(
                    listId = rawId.takeIf { it > 0 },
                    viewModel = editorViewModel,
                    onBack = { mainNavController.popBackStack() },
                    onSaved = { _ ->
                        Toast.makeText(context, "List disimpan", Toast.LENGTH_SHORT).show()
                        mainNavController.popBackStack()
                    },
                    applyStatusInset = false
                )
            }

            composable("tab_settings") {
                var showDeleteDialog by remember { mutableStateOf(false) }
                val deleteAccountViewModel: DeleteAccountViewModel = viewModel()

                SettingScreen(
                    onBack = {
                        mainNavController.navigate("tab_home") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onProfileClick = {
                        mainNavController.navigate("tab_profile") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onAboutClick = {
                        mainNavController.navigate("modal_about")
                    },
                    onPrivacyClick = {
                        mainNavController.navigate("modal_privacy")
                    },
                    onTermsClick = {
                        mainNavController.navigate("modal_terms")
                    },
                    onChangePasswordClick = {
                        mainNavController.navigate("modal_change_password")
                    },
                    onNotificationsClick = {
                        mainNavController.navigate("modal_notification_prefs")
                    },
                    onDeleteAccountClick = { showDeleteDialog = true }
                )

                if (showDeleteDialog) {
                    DeleteAccountDialog(
                        viewModel = deleteAccountViewModel,
                        onDismiss = { showDeleteDialog = false },
                        onDeleted = {
                            showDeleteDialog = false
                            Toast.makeText(context, "Your account has been deleted.", Toast.LENGTH_LONG).show()
                            navController.navigate(NavigationRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }

            // Settings Screen - legacy route fallback
            composable("modal_settings") {
                SettingScreen(
                    onBack = {
                        mainNavController.popBackStack()
                    },
                    onProfileClick = {
                        mainNavController.navigate("tab_profile") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    },
                    onAboutClick = {
                        mainNavController.navigate("modal_about")
                    },
                    onPrivacyClick = {
                        mainNavController.navigate("modal_privacy")
                    },
                    onTermsClick = {
                        mainNavController.navigate("modal_terms")
                    }
                )
            }


            // About Screen
            composable("modal_about") {
                AboutScreen(
                    onBackClick = {
                        mainNavController.popBackStack()
                    }
                )
            }

            // Edit Profile Screen
            composable("modal_edit_profile") {
                EditProfileScreen(
                    onBackClick = {
                        mainNavController.popBackStack()
                    }
                )
            }

            // Privacy Policy Screen
            composable("modal_privacy") {
                PrivacyPolicyScreen(
                    onBack = {
                        mainNavController.popBackStack()
                    }
                )
            }

            // Terms & Conditions Screen
            composable("modal_terms") {
                TermsConditionsScreen(
                    onBack = {
                        mainNavController.popBackStack()
                    }
                )
            }

            // My Tickets Screen
            // Follow Requests (akun private)
            composable("modal_follow_requests") {
                val followRequestsViewModel: FollowRequestsViewModel = viewModel()
                FollowRequestsScreen(
                    viewModel = followRequestsViewModel,
                    onBackClick = { mainNavController.popBackStack() },
                    onUserClick = { userId ->
                        mainNavController.navigate(NavigationRoutes.otherProfileRoute(userId))
                    }
                )
            }

            composable("modal_mytickets") {
                val ticketingRepository = remember { TicketingRepositoryProvider.get() }
                val ticketingFactory = remember(ticketingRepository) { TicketingViewModelFactory(ticketingRepository) }
                val myTicketsViewModel: MyTicketsViewModel = viewModel(factory = ticketingFactory)
                // BARU: state untuk overlay Snap dari halaman My Tickets
                var snapRedirectUrl by remember { mutableStateOf("") } // BARU

                MyTicketsScreen(
                    viewModel = myTicketsViewModel,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onViewTicket = { bookingId ->
                        navController.navigate(NavigationRoutes.eticketRoute(bookingId))
                    },
                    onContinuePay = { redirectUrl -> // DIUBAH: tampilkan overlay Snap, bukan browser
                        snapRedirectUrl = redirectUrl // BARU
                    }
                )

                // BARU: Overlay Snap untuk lanjut bayar dari My Tickets
                if (snapRedirectUrl.isNotBlank()) { // BARU
                    SnapPaymentOverlay( // BARU
                        redirectUrl = snapRedirectUrl, // BARU
                        onDismiss = { snapRedirectUrl = "" }, // BARU
                        onPaymentResult = { snapRedirectUrl = "" } // BARU
                    ) // BARU
                } // BARU
            }

            // Watched Screen - dibuka dari menu Watched di Profile
            composable(
                route = NavigationRoutes.WATCHED,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val watchedViewModel: WatchedViewModel = viewModel(
                    key = "watched_${userId ?: "self"}",
                    factory = factory
                )

                WatchedScreen(
                    viewModel = watchedViewModel,
                    userId = userId,
                    userName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // Review Screen - dibuka dari menu Review di Profile
            composable(
                route = NavigationRoutes.REVIEW,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val reviewViewModel: UserReviewsViewModel = viewModel(
                    key = "review_${userId ?: "self"}",
                    factory = factory
                )

                ReviewScreen(
                    viewModel = reviewViewModel,
                    userId = userId,
                    userName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFilmClick = { filmId ->
                        navController.navigate("detail/$filmId")
                    },
                    onEditReview = { filmId, filmTitle ->
                        navController.navigate(NavigationRoutes.addReviewRoute(filmId, filmTitle))
                    }
                )
            }

            // Following Screen - dibuka dari menu Following di Profile
            composable(
                route = NavigationRoutes.FOLLOWING,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val socialViewModel: SocialViewModel = viewModel()

                FollowingScreen(
                    viewModel = socialViewModel,
                    targetUserId = userId,
                    targetUserName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onNavigateToOtherProfile = { targetId ->
                        mainNavController.navigate(NavigationRoutes.otherProfileRoute(targetId))
                    },
                    onNavigateToMyProfile = {
                        mainNavController.navigate("tab_profile") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    }
                )
            }

            // Follower Screen - dibuka dari menu Follower di Profile
            composable(
                route = NavigationRoutes.FOLLOWER,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType; nullable = true; defaultValue = null },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val socialViewModel: SocialViewModel = viewModel()

                FollowerScreen(
                    viewModel = socialViewModel,
                    targetUserId = userId,
                    targetUserName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onNavigateToOtherProfile = { targetId ->
                        mainNavController.navigate(NavigationRoutes.otherProfileRoute(targetId))
                    },
                    onNavigateToMyProfile = {
                        mainNavController.navigate("tab_profile") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    }
                )
            }

            // Other User Profile Screen
            composable(
                route = NavigationRoutes.OTHER_USER_PROFILE,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId") ?: ""
                OtherUserProfileScreen(
                    userId = userId,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFavoriteClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.userFavoritesRoute(uid, name))
                    },
                    onWatchlistClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.userWatchlistRoute(uid, name))
                    },
                    onWatchedClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.watchedRoute(uid, name))
                    },
                    onReviewClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.reviewRoute(uid, name))
                    },
                    onFollowingClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.followingRoute(uid, name))
                    },
                    onFollowerClick = { uid, name ->
                        mainNavController.navigate(NavigationRoutes.followerRoute(uid, name))
                    },
                    onListsClick = { uid, _ ->
                        mainNavController.navigate("user_lists/$uid")
                    }
                )
            }

            // List publik milik user lain
            composable(
                route = "user_lists/{userId}",
                arguments = listOf(navArgument("userId") { type = NavType.StringType })
            ) { backStackEntry ->
                val targetUserId = backStackEntry.arguments?.getString("userId") ?: ""
                val userListsViewModel: UserListsViewModel = viewModel()
                UserListsScreen(
                    userId = targetUserId,
                    viewModel = userListsViewModel,
                    onBack = { mainNavController.popBackStack() },
                    onListClick = { listId ->
                        mainNavController.navigate("modal_list_detail/$listId")
                    },
                    applyStatusInset = false
                )
            }

            // User Favorites (Scoped to user)
            composable(
                route = NavigationRoutes.USER_FAVORITES,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val favoriteViewModel: FavoriteViewModel = viewModel(
                    key = "fav_${userId ?: "self"}",
                    factory = factory
                )

                FavoriteScreen(
                    viewModel = favoriteViewModel,
                    userId = userId,
                    userName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // User Watchlist (Scoped to user)
            composable(
                route = NavigationRoutes.USER_WATCHLIST,
                arguments = listOf(
                    navArgument("userId") { type = NavType.StringType },
                    navArgument("userName") { type = NavType.StringType; nullable = true; defaultValue = null }
                )
            ) { backStackEntry ->
                val userId = backStackEntry.arguments?.getString("userId")
                val userName = backStackEntry.arguments?.getString("userName")
                val watchlistViewModel: WatchlistViewModel = viewModel(
                    key = "watchlist_${userId ?: "self"}",
                    factory = factory
                )

                WatchlistScreen(
                    viewModel = watchlistViewModel,
                    userId = userId,
                    userName = userName,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }

            // Search Input Screen (Dedicated Fullscreen Search with Tabs)
            composable(NavigationRoutes.SEARCH_INPUT) { backStackEntry ->
                val searchInputViewModel: SearchInputViewModel = viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = factory
                )
                val searchSocialViewModel: SocialViewModel = viewModel(
                    viewModelStoreOwner = backStackEntry
                )

                SearchInputScreen(
                    viewModel = searchInputViewModel,
                    onBackClick = {
                        mainNavController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    },
                    onPersonClick = { personId, name, role ->
                        navController.navigate(NavigationRoutes.personFilmographyRoute(personId, name, role))
                    },
                    onUserClick = { userId, isSelf ->
                        if (isSelf) {
                            mainNavController.navigate("tab_profile") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                restoreState = true
                            }
                        } else {
                            mainNavController.navigate(NavigationRoutes.otherProfileRoute(userId))
                        }
                    },
                    socialViewModel = searchSocialViewModel,
                    onListClick = { listId ->
                        mainNavController.navigate("modal_list_detail/$listId")
                    }
                )
            }

        }
        }
    }
}
