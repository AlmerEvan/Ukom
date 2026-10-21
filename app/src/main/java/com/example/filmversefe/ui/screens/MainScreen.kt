package com.example.filmversefe.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.navigation.FilmViewModelFactory
import com.example.filmversefe.ui.navigation.NavigationRoutes
import com.example.filmversefe.ui.theme.FilmverseMidnightBlack
import com.example.filmversefe.ui.theme.FilmverseOffWhite
import com.example.filmversefe.ui.viewmodel.FavoriteViewModel
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel
import com.example.filmversefe.ui.viewmodel.HomeViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import androidx.compose.runtime.LaunchedEffect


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

    // HomeViewModel di-hoist ke level MainScreen agar pilihan tab kategori
    // tetap terjaga saat user membuka halaman detail lalu kembali.
    val homeViewModel: HomeViewModel = viewModel(factory = factory)

    // Load counts
    LaunchedEffect(Unit) {
        favoriteViewModel.loadFavorites()
        watchlistViewModel.loadWatchlist()
    }

    // Define routes that should show bottom navigation (main tabs only)
    val tabRoutes = listOf("tab_home", "tab_watchlist", "tab_favorite", "tab_profile", "tab_search")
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
                    // Home Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_home",
                        onClick = {
                            mainNavController.navigate("tab_home") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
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
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // Watchlist Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_watchlist",
                        onClick = {
                            mainNavController.navigate("tab_watchlist") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = "Watchlist",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // Favorites Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_favorite",
                        onClick = {
                            mainNavController.navigate("tab_favorite") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = if (currentDestination == "tab_favorite") Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Favorites",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // Profile Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_profile",
                        onClick = {
                            mainNavController.navigate("tab_profile") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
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
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = FilmverseOffWhite,
                            unselectedIconColor = Color(0xFF666666),
                            indicatorColor = Color.Transparent
                        )
                    )

                    // Search Tab
                    NavigationBarItem(
                        selected = currentDestination == "tab_search",
                        onClick = {
                            mainNavController.navigate("tab_search") {
                                popUpTo(mainNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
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
        NavHost(
            navController = mainNavController,
            startDestination = "tab_home",
            modifier = Modifier
                .background(FilmverseMidnightBlack)
                .padding(innerPadding)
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
                    onBackClick = {
                        // Kembali ke Home saat Search dibuka sebagai tab
                        mainNavController.navigate("tab_home") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    },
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
                        mainNavController.navigate("modal_settings")
                    },
                    onFavoriteClick = {
                        mainNavController.navigate("tab_favorite") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
                    },
                    onWatchlistClick = {
                        mainNavController.navigate("tab_watchlist") {
                            popUpTo(mainNavController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            restoreState = true
                        }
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

            // Settings Screen - dibuka dari ikon Settings di Profile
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

        }
    }
}
