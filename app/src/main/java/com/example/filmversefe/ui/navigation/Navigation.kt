package com.example.filmversefe.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.AuthRepositoryProvider
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.screens.AboutScreen
import com.example.filmversefe.ui.screens.AvailabilityScreen
import com.example.filmversefe.ui.screens.LoginScreen
import com.example.filmversefe.ui.screens.MainScreen
import com.example.filmversefe.ui.screens.MovieDetailScreen
import com.example.filmversefe.ui.screens.OtpVerificationScreen
import com.example.filmversefe.ui.screens.PrivacyPolicyScreen
import com.example.filmversefe.ui.screens.RegisterScreen
import com.example.filmversefe.ui.screens.SettingScreen
import com.example.filmversefe.ui.screens.SplashScreen
import com.example.filmversefe.ui.screens.TermsConditionsScreen
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import com.example.filmversefe.ui.viewmodel.AuthViewModelFactory
import com.example.filmversefe.ui.viewmodel.DetailViewModel
import com.example.filmversefe.ui.viewmodel.FavoriteViewModel
import com.example.filmversefe.ui.viewmodel.HomeViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel

/**
 * Factory untuk membuat ViewModel dengan repository dependency
 */
class FilmViewModelFactory(private val repository: FilmRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when (modelClass) {
            HomeViewModel::class.java -> HomeViewModel(repository) as T
            DetailViewModel::class.java -> DetailViewModel(repository) as T
            SearchViewModel::class.java -> SearchViewModel(repository) as T
            FavoriteViewModel::class.java -> FavoriteViewModel(repository) as T
            WatchlistViewModel::class.java -> WatchlistViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

/**
 * Navigation Routes untuk FILMVERSE
 *
 * Mendefinisikan semua screen dan route path
 */
object NavigationRoutes {
    const val SPLASH = "splash"
    const val MAIN = "main"
    const val DETAIL = "detail/{filmId}"
    const val AVAILABILITY = "availability/{filmId}"

    // ========== AUTH ROUTES ==========
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val OTP = "otp?email={email}&name={name}"

    // ✅ Added routes
    const val SETTINGS = "settings"
    const val PRIVACY = "privacy"
    const val TERMS = "terms"
    const val ABOUT = "about"

    fun availabilityRoute(filmId: String) = "availability/$filmId"

    /**
     * Route halaman verifikasi OTP.
     *
     * @param email Email tujuan OTP
     * @param name Nama pengguna (kosong bila alur login, bukan registrasi)
     */
    fun otpRoute(email: String, name: String? = null): String {
        return "otp?email=${Uri.encode(email)}&name=${Uri.encode(name.orEmpty())}"
    }
}

/**
 * Navigation Host untuk FILMVERSE
 *
 * Alur aplikasi:
 * 1. Splash Screen (entry point) -> cek status login
 * 2. Belum login -> Login (tidak bisa mengakses halaman aplikasi lain)
 * 3. Sudah login -> Main Screen (dengan bottom navigation)
 *
 * @param navController Navigation controller
 * @param context Android Context untuk membuka YouTube
 * @param startDestination Starting route (default: splash)
 */
@Composable
fun FilmVerseNavHost(
    navController: NavHostController = rememberNavController(),
    context: Context,
    startDestination: String = NavigationRoutes.SPLASH
) {
    val userPreferences = remember { UserPreferences(context) }
    val authRepository = remember { AuthRepositoryProvider.get(context) }
    val authViewModel: AuthViewModel = viewModel(
        factory = AuthViewModelFactory(authRepository)
    )

    val signedIn = authViewModel.signedIn

    // Event: autentikasi berhasil -> masuk ke Home & hapus seluruh back stack
    LaunchedEffect(signedIn) {
        if (signedIn) {
            authViewModel.consumeSignedIn()
            navController.navigate(NavigationRoutes.MAIN) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ========== SPLASH SCREEN ==========
        composable(NavigationRoutes.SPLASH) {
            SplashScreen(
                isLoggedIn = userPreferences.isLoggedIn,
                onNavigateToHome = {
                    navController.navigate(NavigationRoutes.MAIN) {
                        popUpTo(NavigationRoutes.SPLASH) { inclusive = true }
                    }
                },
                onNavigateToLogin = {
                    navController.navigate(NavigationRoutes.LOGIN) {
                        popUpTo(NavigationRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        // ========== LOGIN ==========
        // Login memakai email tanpa OTP (navigasi ke Home dilakukan oleh
        // event `signedIn` pada AuthViewModel).
        composable(NavigationRoutes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onRegisterClick = {
                    navController.navigate(NavigationRoutes.REGISTER)
                }
            )
        }

        // ========== REGISTER ==========
        composable(NavigationRoutes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onOtpRequested = { email, name ->
                    navController.navigate(NavigationRoutes.otpRoute(email, name))
                },
                onLoginClick = {
                    navController.navigate(NavigationRoutes.LOGIN) {
                        popUpTo(NavigationRoutes.REGISTER) { inclusive = true }
                    }
                }
            )
        }

        // ========== VERIFIKASI OTP ==========
        composable(
            route = NavigationRoutes.OTP,
            arguments = listOf(
                navArgument("email") {
                    type = NavType.StringType
                    defaultValue = ""
                },
                navArgument("name") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val email = backStackEntry.arguments?.getString("email").orEmpty()
            val name = backStackEntry.arguments?.getString("name").orEmpty()

            OtpVerificationScreen(
                viewModel = authViewModel,
                email = email,
                name = name.ifEmpty { null },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // ========== MAIN SCREEN dengan Bottom Navigation ==========
        composable(NavigationRoutes.MAIN) {
            RequireAuth(navController = navController) {
                MainScreen(
                    navController = navController
                )
            }
        }

        // ========== DETAIL SCREEN ==========
        composable(
            route = NavigationRoutes.DETAIL,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: DetailViewModel = viewModel(factory = factory)
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""

                MovieDetailScreen(
                    viewModel = viewModel,
                    filmId = filmId,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onTrailerClick = {
                        // Open YouTube trailer
                        viewModel.film?.trailerUrl?.let { url ->
                            val intent = Intent(Intent.ACTION_VIEW, url.toUri())
                            context.startActivity(intent)
                        }
                    },
                    onAvailabilityClick = { id ->
                        navController.navigate(NavigationRoutes.availabilityRoute(id))
                    },
                    onRequireLogin = {
                        navController.navigate(NavigationRoutes.LOGIN)
                    }
                )
            }
        }

        // ========== AVAILABILITY SCREEN ==========
        composable(
            route = NavigationRoutes.AVAILABILITY,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val repository = FilmRepository(RetrofitClient.getApiService())
            val factory = FilmViewModelFactory(repository)
            val viewModel: DetailViewModel = viewModel(factory = factory)
            val filmId = backStackEntry.arguments?.getString("filmId") ?: ""

            LaunchedEffect(filmId) {
                viewModel.loadFilm(filmId)
            }

            AvailabilityScreen(
                viewModel = viewModel,
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        // ========== SETTINGS SCREEN ==========
        composable(NavigationRoutes.SETTINGS) {
            RequireAuth(navController = navController) {
                SettingScreen(
                    onBack = { navController.popBackStack() },
                    onPrivacyClick = {
                        navController.navigate(NavigationRoutes.PRIVACY)
                    },
                    onTermsClick = {
                        navController.navigate(NavigationRoutes.TERMS)
                    },
                    onAboutClick = {
                        navController.navigate(NavigationRoutes.ABOUT)
                    }
                )
            }
        }

        // ========== PRIVACY POLICY ==========
        composable(NavigationRoutes.PRIVACY) {
            RequireAuth(navController = navController) {
                PrivacyPolicyScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ========== TERMS OF SERVICE ==========
        composable(NavigationRoutes.TERMS) {
            RequireAuth(navController = navController) {
                TermsConditionsScreen(
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ========== ABOUT SCREEN ==========
        composable(NavigationRoutes.ABOUT) {
            RequireAuth(navController = navController) {
                AboutScreen(
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}

/**
 * Auth Guard.
 *
 * Halaman aplikasi (Home, Detail, Profile, dll.) hanya boleh dibuka ketika
 * pengguna sudah login. Bila belum login, pengguna langsung diarahkan ke
 * halaman Login dan seluruh back stack dibersihkan.
 */
@Composable
private fun RequireAuth(
    navController: NavHostController,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val userPreferences = remember(context) { UserPreferences(context) }
    val isLoggedIn = userPreferences.isLoggedIn

    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            navController.navigate(NavigationRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    if (isLoggedIn) {
        content()
    }
}
