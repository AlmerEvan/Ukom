package com.example.filmversefe.ui.navigation

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.net.toUri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.navigation.navDeepLink
import androidx.navigation.navArgument
import com.example.filmversefe.data.api.RetrofitClient
import com.example.filmversefe.data.local.UserPreferences
import com.example.filmversefe.data.repository.AuthRepositoryProvider
import com.example.filmversefe.data.repository.FilmRepository
import com.example.filmversefe.ui.screens.AboutScreen
import com.example.filmversefe.ui.screens.AddReviewScreen
import com.example.filmversefe.ui.screens.AllReviewsScreen
import com.example.filmversefe.ui.screens.ReviewCommentsScreen
import com.example.filmversefe.ui.screens.AvailabilityScreen
import com.example.filmversefe.ui.screens.BookingStatusScreen
import com.example.filmversefe.ui.screens.BookingSummaryScreen
import com.example.filmversefe.ui.screens.CinemaInfoScreen
import com.example.filmversefe.ui.screens.CinemaOwnerHomeScreen
import com.example.filmversefe.ui.screens.CinemaPickerScreen
import com.example.filmversefe.ui.screens.ETicketScreen
import com.example.filmversefe.ui.screens.ForgotPasswordScreen
import com.example.filmversefe.ui.screens.LoginScreen
import com.example.filmversefe.ui.screens.MainScreen
import com.example.filmversefe.ui.screens.ManageShowtimesScreen
import com.example.filmversefe.ui.screens.ManageStudiosScreen
import com.example.filmversefe.ui.screens.ManageFilmsScreen
import com.example.filmversefe.ui.screens.AddFilmSubmissionScreen
import com.example.filmversefe.ui.screens.MovieDetailScreen
import com.example.filmversefe.ui.screens.RelatedSimilarFilmsScreen
import com.example.filmversefe.ui.screens.GenreFilmsScreen
import com.example.filmversefe.ui.screens.PersonFilmographyScreen
import com.example.filmversefe.ui.screens.OtpVerificationScreen
import com.example.filmversefe.ui.screens.PendingApprovalScreen
import com.example.filmversefe.ui.screens.PrivacyPolicyScreen
import com.example.filmversefe.ui.screens.RegisterCinemaOwnerScreen
import com.example.filmversefe.ui.screens.RegisterScreen
import com.example.filmversefe.ui.screens.RejectedScreen
import com.example.filmversefe.ui.screens.SalesReportScreen
import com.example.filmversefe.ui.screens.SeatPickerScreen
import com.example.filmversefe.ui.screens.SettingScreen
import com.example.filmversefe.ui.screens.ShowtimePickerScreen
import com.example.filmversefe.ui.screens.SplashScreen
import com.example.filmversefe.ui.screens.TermsConditionsScreen
import com.example.filmversefe.data.repository.TicketingRepository
import com.example.filmversefe.data.repository.TicketingRepositoryProvider
import com.example.filmversefe.ui.viewmodel.RegisterCinemaOwnerViewModel
import com.example.filmversefe.ui.viewmodel.RegisterCinemaOwnerViewModelFactory
import com.example.filmversefe.data.repository.AccountRepository
import com.example.filmversefe.ui.screens.BlockedAccountsScreen
import com.example.filmversefe.ui.screens.ChangePasswordScreen
import com.example.filmversefe.ui.screens.DeleteAccountDialog
import com.example.filmversefe.ui.screens.ListDetailScreen
import com.example.filmversefe.ui.screens.MyListsScreen
import com.example.filmversefe.ui.screens.NotificationPreferencesScreen
import com.example.filmversefe.ui.viewmodel.BlockedAccountsViewModel
import com.example.filmversefe.ui.viewmodel.ChangePasswordViewModel
import com.example.filmversefe.ui.viewmodel.DeleteAccountViewModel
import com.example.filmversefe.ui.viewmodel.MyListsViewModel
import com.example.filmversefe.ui.viewmodel.NotificationPreferencesViewModel
import com.example.filmversefe.ui.viewmodel.owner.CinemaInfoViewModel
import com.example.filmversefe.ui.viewmodel.owner.ManageShowtimesViewModel
import com.example.filmversefe.ui.viewmodel.owner.ManageStudiosViewModel
import com.example.filmversefe.ui.viewmodel.owner.SalesReportViewModel
import com.example.filmversefe.ui.viewmodel.owner.ManageFilmsViewModel
import com.example.filmversefe.ui.viewmodel.owner.FilmSubmissionTab
import com.example.filmversefe.ui.viewmodel.owner.AddFilmSubmissionViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.BookingStatusViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.BookingSummaryViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.CinemaPickerViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.MyTicketsViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.SeatPickerViewModel
import com.example.filmversefe.ui.viewmodel.ticketing.ShowtimePickerViewModel
import com.example.filmversefe.ui.viewmodel.AuthViewModel
import com.example.filmversefe.ui.viewmodel.AuthViewModelFactory
import com.example.filmversefe.ui.viewmodel.DetailViewModel
import com.example.filmversefe.ui.viewmodel.FavoriteViewModel
import com.example.filmversefe.ui.viewmodel.ForgotPasswordViewModel
import com.example.filmversefe.ui.viewmodel.ForgotPasswordViewModelFactory
import com.example.filmversefe.ui.viewmodel.HomeViewModel
import com.example.filmversefe.ui.viewmodel.NotificationViewModel
import com.example.filmversefe.ui.viewmodel.SearchViewModel
import com.example.filmversefe.ui.viewmodel.SearchInputViewModel
import com.example.filmversefe.ui.viewmodel.WatchlistViewModel
import com.example.filmversefe.ui.viewmodel.WatchedViewModel
import com.example.filmversefe.ui.viewmodel.RelatedSimilarViewModel
import com.example.filmversefe.ui.viewmodel.AddReviewViewModel
import com.example.filmversefe.ui.viewmodel.AllReviewsViewModel
import com.example.filmversefe.ui.viewmodel.ReviewCommentsViewModel
import com.example.filmversefe.ui.viewmodel.ReviewCommentsViewModelFactory
import com.example.filmversefe.ui.viewmodel.GenreFilmsViewModel
import com.example.filmversefe.ui.viewmodel.PersonFilmographyViewModel
import com.example.filmversefe.ui.viewmodel.UserReviewsViewModel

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
            SearchInputViewModel::class.java -> SearchInputViewModel(repository) as T
            FavoriteViewModel::class.java -> FavoriteViewModel(repository) as T
            WatchlistViewModel::class.java -> WatchlistViewModel(repository) as T
            WatchedViewModel::class.java -> WatchedViewModel(repository) as T
            UserReviewsViewModel::class.java -> UserReviewsViewModel(repository) as T
            RelatedSimilarViewModel::class.java -> RelatedSimilarViewModel(repository) as T
            GenreFilmsViewModel::class.java -> GenreFilmsViewModel(repository) as T
            PersonFilmographyViewModel::class.java -> PersonFilmographyViewModel(repository) as T
            NotificationViewModel::class.java -> NotificationViewModel(repository) as T
            AllReviewsViewModel::class.java -> AllReviewsViewModel(repository) as T
            AddReviewViewModel::class.java -> AddReviewViewModel(repository) as T
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}

/**
 * Factory untuk ViewModel pengaturan akun (password, blokir, notifikasi, list).
 */
class AccountViewModelFactory(
    private val repository: AccountRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        ChangePasswordViewModel::class.java           -> ChangePasswordViewModel(repository) as T
        DeleteAccountViewModel::class.java            -> DeleteAccountViewModel(repository) as T
        BlockedAccountsViewModel::class.java          -> BlockedAccountsViewModel(repository) as T
        NotificationPreferencesViewModel::class.java  -> NotificationPreferencesViewModel(repository) as T
        MyListsViewModel::class.java                  -> MyListsViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}

/**
 * Factory untuk membuat ViewModel ticketing dengan [TicketingRepository].
 */
class TicketingViewModelFactory(
    private val repository: TicketingRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when (modelClass) {
        CinemaPickerViewModel::class.java   -> CinemaPickerViewModel(repository) as T
        ShowtimePickerViewModel::class.java -> ShowtimePickerViewModel(repository) as T
        SeatPickerViewModel::class.java     -> SeatPickerViewModel(repository) as T
        BookingSummaryViewModel::class.java -> BookingSummaryViewModel(repository) as T
        BookingStatusViewModel::class.java  -> BookingStatusViewModel(repository) as T
        MyTicketsViewModel::class.java      -> MyTicketsViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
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
    const val ALL_REVIEWS = "all_reviews/{filmId}?title={title}"
    const val REVIEW_COMMENTS = "review_comments/{reviewId}"
    const val ADD_REVIEW = "add_review/{filmId}?title={title}"
    const val AVAILABILITY = "availability/{filmId}"

    // ========== AUTH ROUTES ==========
    const val SEARCH_INPUT = "search_input"
    const val LOGIN = "login"
    const val FORGOT_PASSWORD = "forgot_password"
    const val REGISTER = "register"
    const val REGISTER_CINEMA_OWNER = "register_cinema_owner"
    const val PENDING_APPROVAL = "pending_approval"
    const val REJECTED = "rejected"
    const val CINEMA_OWNER_HOME = "cinema_owner_home"
    const val CINEMA_INFO = "cinema_info"
    const val MANAGE_STUDIOS = "manage_studios"
    const val MANAGE_SHOWTIMES = "manage_showtimes"
    const val SALES_REPORT = "sales_report"
    const val MANAGE_FILMS = "manage_films"
    const val ADD_FILM_SUBMISSION = "add_film_submission"
    const val OTP = "otp?email={email}&name={name}"

    // ✅ Added routes
    const val SETTINGS = "settings"
    const val CHANGE_PASSWORD = "settings/change-password"
    const val NOTIFICATION_PREFERENCES = "settings/notifications"
    const val BLOCKED_ACCOUNTS = "settings/blocked"
    const val MY_LISTS = "settings/lists"
    const val LIST_DETAIL = "settings/lists/{listId}"
    const val PRIVACY = "privacy"
    const val TERMS = "terms"
    const val ABOUT = "about"
    const val RELATED_FILMS = "related_films/{filmId}"
    const val SIMILAR_FILMS = "similar_films/{filmId}"
    const val GENRE_FILMS = "genre_films/{genre}"
    const val PERSON_FILMOGRAPHY = "person_filmography/{personId}?name={name}&role={role}"
    const val REVIEW = "modal_review?userId={userId}&userName={userName}"
    const val FOLLOWING = "modal_following?userId={userId}&userName={userName}"
    const val FOLLOWER = "modal_follower?userId={userId}&userName={userName}"
    const val WATCHED = "modal_watched?userId={userId}&userName={userName}"
    const val OTHER_USER_PROFILE = "other_profile/{userId}"
    const val USER_FAVORITES = "user_favorites/{userId}?userName={userName}"
    const val USER_WATCHLIST = "user_watchlist/{userId}?userName={userName}"

    // ========== FILTER ROUTES ==========
    const val FILTERS = "filters"
    const val SORT_BY = "sort_by"
    const val DECADE = "decade"
    const val GENRE_FILTER = "genre_filter"
    const val COUNTRY_FILTER = "country_filter"

    fun otherProfileRoute(userId: String) = "other_profile/$userId"
    fun watchedRoute(userId: String? = null, userName: String? = null): String {
        return if (userId != null) "modal_watched?userId=${Uri.encode(userId)}&userName=${Uri.encode(userName.orEmpty())}" else "modal_watched"
    }
    fun reviewRoute(userId: String? = null, userName: String? = null): String {
        return if (userId != null) "modal_review?userId=${Uri.encode(userId)}&userName=${Uri.encode(userName.orEmpty())}" else "modal_review"
    }
    fun followingRoute(userId: String? = null, userName: String? = null): String {
        return if (userId != null) "modal_following?userId=${Uri.encode(userId)}&userName=${Uri.encode(userName.orEmpty())}" else "modal_following"
    }
    fun followerRoute(userId: String? = null, userName: String? = null): String {
        return if (userId != null) "modal_follower?userId=${Uri.encode(userId)}&userName=${Uri.encode(userName.orEmpty())}" else "modal_follower"
    }
    fun userFavoritesRoute(userId: String, userName: String? = null): String {
        return "user_favorites/${Uri.encode(userId)}?userName=${Uri.encode(userName.orEmpty())}"
    }
    fun userWatchlistRoute(userId: String, userName: String? = null): String {
        return "user_watchlist/${Uri.encode(userId)}?userName=${Uri.encode(userName.orEmpty())}"
    }

    fun availabilityRoute(filmId: String) = "availability/$filmId"    fun relatedFilmsRoute(filmId: String) = "related_films/$filmId"
    fun similarFilmsRoute(filmId: String) = "similar_films/$filmId"
    fun genreFilmsRoute(genre: String) = "genre_films/${Uri.encode(genre)}"
    fun personFilmographyRoute(personId: String, name: String, role: String) =
        "person_filmography/${Uri.encode(personId)}?name=${Uri.encode(name)}&role=${Uri.encode(role)}"

    fun allReviewsRoute(filmId: String, title: String? = null) =
        "all_reviews/$filmId?title=${Uri.encode(title.orEmpty())}"

    fun reviewCommentsRoute(reviewId: Long) = "review_comments/$reviewId"

    fun addReviewRoute(filmId: String, title: String? = null) =
        "add_review/$filmId?title=${Uri.encode(title.orEmpty())}"

    // ========== TICKETING ROUTES ==========
    const val CINEMA_PICKER = "ticketing/cinemas/{filmId}/{providerId}"
    const val SHOWTIME_PICKER = "ticketing/showtimes/{filmId}/{cinemaId}/{cinemaName}"
    const val SEAT_PICKER = "ticketing/seats/{showtimeId}/{cinemaName}/{filmTitle}/{startTime}"
    const val BOOKING_SUMMARY = "ticketing/summary/{showtimeId}/{seatIds}/{cinemaName}/{filmTitle}/{startTime}/{filmId}/{price}"
    const val BOOKING_STATUS = "ticketing/status/{bookingId}/{redirectUrl}"
    const val ETICKET = "ticketing/eticket/{bookingId}"

    fun cinemaPickerRoute(filmId: String, providerId: Int) =
        "ticketing/cinemas/$filmId/$providerId"

    fun showtimePickerRoute(filmId: String, cinemaId: Int, cinemaName: String, filmTitle: String) =
        "ticketing/showtimes/$filmId/$cinemaId/${Uri.encode(cinemaName)}"

    fun seatPickerRoute(showtimeId: Int, cinemaName: String, filmTitle: String, startTime: String) =
        "ticketing/seats/$showtimeId/${Uri.encode(cinemaName)}/${Uri.encode(filmTitle)}/${Uri.encode(startTime)}"

    fun bookingSummaryRoute(
        showtimeId: Int,
        seatIds: List<Int>,
        cinemaName: String,
        filmTitle: String,
        startTime: String,
        filmId: String,
        price: Long
    ) = "ticketing/summary/$showtimeId/${seatIds.joinToString(",")}/${Uri.encode(cinemaName)}/${Uri.encode(filmTitle)}/${Uri.encode(startTime)}/$filmId/$price"

    fun bookingStatusRoute(bookingId: Int, redirectUrl: String) =
        "ticketing/status/$bookingId/${Uri.encode(redirectUrl)}"

    fun eticketRoute(bookingId: Int) =
        "ticketing/eticket/$bookingId"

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

    val ticketingRepository = remember { TicketingRepositoryProvider.get() }
    val ticketingFactory = remember(ticketingRepository) { TicketingViewModelFactory(ticketingRepository) }

    val accountRepository = remember { AccountRepository() }
    val accountFactory = remember(accountRepository) { AccountViewModelFactory(accountRepository) }

    // Deep link filmverse://film/{id} saat aplikasi dibuka dari tautan.
    LaunchedEffect(Unit) {
        val activity = context as? android.app.Activity
        activity?.intent?.let { navController.handleDeepLink(it) }
    }

    val signedIn = authViewModel.signedIn

    fun getPostLoginRoute(): String {
        return when (userPreferences.role) {
            "cinema_owner" -> {
                when {
                    userPreferences.isActiveUser || userPreferences.applicationStatus == "approved" ->
                        NavigationRoutes.CINEMA_OWNER_HOME
                    userPreferences.applicationStatus == "rejected" ->
                        NavigationRoutes.REJECTED
                    else ->
                        NavigationRoutes.PENDING_APPROVAL
                }
            }
            "admin" -> {
                Toast.makeText(context, "Administrator accounts can only sign in through the Web Admin at /admin.", Toast.LENGTH_LONG).show()
                authRepository.logout()
                NavigationRoutes.LOGIN
            }
            else -> NavigationRoutes.MAIN
        }
    }

    // Event: autentikasi berhasil -> routing sesuai role & hapus seluruh back stack
    LaunchedEffect(signedIn) {
        if (signedIn) {
            authViewModel.consumeSignedIn()
            val targetRoute = getPostLoginRoute()
            navController.navigate(targetRoute) {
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
                    val targetRoute = getPostLoginRoute()
                    navController.navigate(targetRoute) {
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
                },
                onRegisterCinemaOwnerClick = {
                    navController.navigate(NavigationRoutes.REGISTER_CINEMA_OWNER)
                },
                onForgotPasswordClick = {
                    navController.navigate(NavigationRoutes.FORGOT_PASSWORD)
                },
                onOtpRequired = { email ->
                    // Perangkat baru: verifikasi kode OTP sebelum sesi dibuat.
                    navController.navigate(NavigationRoutes.otpRoute(email, ""))
                }
            )
        }

        // ========== FORGOT PASSWORD (email -> OTP -> password baru) ==========
        composable(NavigationRoutes.FORGOT_PASSWORD) {
            val forgotPasswordViewModel: ForgotPasswordViewModel = viewModel(
                factory = ForgotPasswordViewModelFactory(authRepository)
            )
            ForgotPasswordScreen(
                viewModel = forgotPasswordViewModel,
                onBackToSignIn = {
                    navController.popBackStack()
                }
            )
        }

        // ========== REGISTER CINEMA OWNER ==========
        composable(NavigationRoutes.REGISTER_CINEMA_OWNER) {
            val registerOwnerViewModel: RegisterCinemaOwnerViewModel = viewModel(
                factory = RegisterCinemaOwnerViewModelFactory(authRepository)
            )
            RegisterCinemaOwnerScreen(
                viewModel = registerOwnerViewModel,
                onBackClick = {
                    navController.popBackStack()
                },
                onSuccess = {
                    navController.navigate(NavigationRoutes.PENDING_APPROVAL) {
                        popUpTo(NavigationRoutes.LOGIN) { inclusive = false }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ========== PENDING APPROVAL ==========
        composable(NavigationRoutes.PENDING_APPROVAL) {
            PendingApprovalScreen(
                authRepository = authRepository,
                userPreferences = userPreferences,
                onApproved = {
                    navController.navigate(NavigationRoutes.CINEMA_OWNER_HOME) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onRejected = {
                    navController.navigate(NavigationRoutes.REJECTED) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onLogout = {
                    navController.navigate(NavigationRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ========== REJECTED APPLICATION ==========
        composable(NavigationRoutes.REJECTED) {
            RejectedScreen(
                authRepository = authRepository,
                userPreferences = userPreferences,
                onReapply = {
                    navController.navigate(NavigationRoutes.REGISTER_CINEMA_OWNER)
                },
                onLogout = {
                    navController.navigate(NavigationRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ========== CINEMA OWNER HOME ==========
        composable(NavigationRoutes.CINEMA_OWNER_HOME) {
            CinemaOwnerHomeScreen(
                authRepository = authRepository,
                userPreferences = userPreferences,
                onNavigateToCinemaInfo = {
                    navController.navigate(NavigationRoutes.CINEMA_INFO)
                },
                onNavigateToManageStudios = {
                    navController.navigate(NavigationRoutes.MANAGE_STUDIOS)
                },
                onNavigateToManageShowtimes = {
                    navController.navigate(NavigationRoutes.MANAGE_SHOWTIMES)
                },
                onNavigateToSalesReport = {
                    navController.navigate(NavigationRoutes.SALES_REPORT)
                },
                onNavigateToManageFilms = {
                    navController.navigate(NavigationRoutes.MANAGE_FILMS)
                },
                onLogout = {
                    navController.navigate(NavigationRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        // ========== CINEMA INFO ==========
        composable(NavigationRoutes.CINEMA_INFO) {
            val viewModel: CinemaInfoViewModel = viewModel()
            CinemaInfoScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== MANAGE STUDIOS ==========
        composable(NavigationRoutes.MANAGE_STUDIOS) {
            val viewModel: ManageStudiosViewModel = viewModel()
            ManageStudiosScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== MANAGE SHOWTIMES ==========
        composable(NavigationRoutes.MANAGE_SHOWTIMES) {
            val viewModel: ManageShowtimesViewModel = viewModel()
            ManageShowtimesScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== SALES REPORT ==========
        composable(NavigationRoutes.SALES_REPORT) {
            val viewModel: SalesReportViewModel = viewModel()
            SalesReportScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() }
            )
        }

        // ========== MANAGE FILMS (Film Submission) ==========
        composable(NavigationRoutes.MANAGE_FILMS) {
            val viewModel: ManageFilmsViewModel = viewModel()
            ManageFilmsScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAddFilm = { navController.navigate(NavigationRoutes.ADD_FILM_SUBMISSION) }
            )
        }

        // ========== ADD FILM SUBMISSION ==========
        composable(NavigationRoutes.ADD_FILM_SUBMISSION) {
            val viewModel: AddFilmSubmissionViewModel = viewModel()
            AddFilmSubmissionScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onSubmitSuccess = {
                    // Film langsung approved: tampilkan tab Approved agar film baru terlihat
                    val manageFilmsEntry = runCatching {
                        navController.getBackStackEntry(NavigationRoutes.MANAGE_FILMS)
                    }.getOrNull()
                    if (manageFilmsEntry != null) {
                        val manageVm = androidx.lifecycle.ViewModelProvider(manageFilmsEntry)[ManageFilmsViewModel::class.java]
                        manageVm.selectTab(FilmSubmissionTab.APPROVED)
                        manageVm.loadSubmissions()
                    }
                    navController.popBackStack()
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
                },
                onRegisterCinemaOwnerClick = {
                    navController.navigate(NavigationRoutes.REGISTER_CINEMA_OWNER)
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
            ),
            deepLinks = listOf(
                navDeepLink { uriPattern = "filmverse://film/{filmId}" }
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
                    onBuyTicketsClick = { id, providerId ->
                        navController.navigate(NavigationRoutes.cinemaPickerRoute(id, providerId))
                    },
                    onRequireLogin = {
                        navController.navigate(NavigationRoutes.LOGIN)
                    },
                    onFilmClick = { id ->
                        navController.navigate("detail/$id")
                    },
                    onRelatedClick = { id ->
                        navController.navigate(NavigationRoutes.relatedFilmsRoute(id))
                    },
                    onSimilarClick = { id ->
                        navController.navigate(NavigationRoutes.similarFilmsRoute(id))
                    },
                    onGenreClick = { genre ->
                        navController.navigate(NavigationRoutes.genreFilmsRoute(genre))
                    },
                    onPersonClick = { personId, name, role ->
                        navController.navigate(NavigationRoutes.personFilmographyRoute(personId, name, role))
                    },
                    onSeeAllReviews = {
                        navController.navigate(
                            NavigationRoutes.allReviewsRoute(filmId, viewModel.film?.title)
                        )
                    },
                    onWriteReview = {
                        navController.navigate(
                            NavigationRoutes.addReviewRoute(filmId, viewModel.film?.title)
                        )
                    },
                    onOpenComments = { reviewId ->
                        navController.navigate(NavigationRoutes.reviewCommentsRoute(reviewId))
                    }
                )
            }
        }

        // ========== ALL REVIEWS (See all) SCREEN ==========
        composable(
            route = NavigationRoutes.ALL_REVIEWS,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: AllReviewsViewModel = viewModel(factory = factory)
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                val filmTitle = backStackEntry.arguments?.getString("title") ?: ""

                AllReviewsScreen(
                    filmId = filmId,
                    filmTitle = filmTitle,
                    viewModel = viewModel,
                    onOpenComments = { reviewId ->
                        navController.navigate(NavigationRoutes.reviewCommentsRoute(reviewId))
                    },
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ========== KOMENTAR REVIEW ==========
        composable(
            route = NavigationRoutes.REVIEW_COMMENTS,
            arguments = listOf(navArgument("reviewId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val reviewId = backStackEntry.arguments?.getInt("reviewId") ?: 0
                val commentsViewModel: ReviewCommentsViewModel = viewModel(
                    factory = ReviewCommentsViewModelFactory()
                )

                ReviewCommentsScreen(
                    reviewId = reviewId,
                    viewModel = commentsViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // ========== ADD / EDIT REVIEW SCREEN ==========
        composable(
            route = NavigationRoutes.ADD_REVIEW,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType },
                navArgument("title") {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: AddReviewViewModel = viewModel(factory = factory)
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                val filmTitle = backStackEntry.arguments?.getString("title") ?: ""

                AddReviewScreen(
                    filmId = filmId,
                    filmTitle = filmTitle,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onSubmitted = {
                        navController.popBackStack()
                    }
                )
            }
        }

        // ========== RELATED FILMS SCREEN ==========
        composable(
            route = NavigationRoutes.RELATED_FILMS,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: RelatedSimilarViewModel = viewModel(factory = factory)
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""

                RelatedSimilarFilmsScreen(
                    title = "Related Films",
                    filmId = filmId,
                    isSimilar = false,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }
        }

        // ========== SIMILAR FILMS SCREEN ==========
        composable(
            route = NavigationRoutes.SIMILAR_FILMS,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: RelatedSimilarViewModel = viewModel(factory = factory)
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""

                RelatedSimilarFilmsScreen(
                    title = "Similar Films",
                    filmId = filmId,
                    isSimilar = true,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }
        }

        // ========== GENRE FILMS SCREEN ==========
        composable(
            route = NavigationRoutes.GENRE_FILMS,
            arguments = listOf(
                navArgument("genre") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: GenreFilmsViewModel = viewModel(factory = factory)
                val rawGenre = backStackEntry.arguments?.getString("genre") ?: ""
                val genre = Uri.decode(rawGenre)

                GenreFilmsScreen(
                    genre = genre,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
                    }
                )
            }
        }

        // ========== PERSON FILMOGRAPHY SCREEN ==========
        composable(
            route = NavigationRoutes.PERSON_FILMOGRAPHY,
            arguments = listOf(
                navArgument("personId") { type = NavType.StringType },
                navArgument("name") { type = NavType.StringType; defaultValue = "" },
                navArgument("role") { type = NavType.StringType; defaultValue = "cast" }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val repository = FilmRepository(RetrofitClient.getApiService())
                val factory = FilmViewModelFactory(repository)
                val viewModel: PersonFilmographyViewModel = viewModel(factory = factory)
                val personId = backStackEntry.arguments?.getString("personId") ?: ""
                val rawName = backStackEntry.arguments?.getString("name") ?: ""
                val name = Uri.decode(rawName)
                val role = backStackEntry.arguments?.getString("role") ?: "cast"

                PersonFilmographyScreen(
                    personId = personId,
                    name = name,
                    role = role,
                    viewModel = viewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onFilmClick = { film ->
                        navController.navigate("detail/${film.id}")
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
                var showDeleteDialog by remember { mutableStateOf(false) }
                val deleteAccountViewModel: DeleteAccountViewModel =
                    viewModel(factory = accountFactory)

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
                    },
                    onChangePasswordClick = {
                        navController.navigate(NavigationRoutes.CHANGE_PASSWORD)
                    },
                    onNotificationsClick = {
                        navController.navigate(NavigationRoutes.NOTIFICATION_PREFERENCES)
                    },
                    onDeleteAccountClick = { showDeleteDialog = true }
                )

                if (showDeleteDialog) {
                    DeleteAccountDialog(
                        viewModel = deleteAccountViewModel,
                        onDismiss = { showDeleteDialog = false },
                        onDeleted = {
                            showDeleteDialog = false
                            authViewModel.logout()
                            Toast.makeText(
                                context,
                                "Your account has been deleted.",
                                Toast.LENGTH_LONG
                            ).show()
                            navController.navigate(NavigationRoutes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }

        // ========== CHANGE PASSWORD ==========
        composable(NavigationRoutes.CHANGE_PASSWORD) {
            RequireAuth(navController = navController) {
                val changePasswordViewModel: ChangePasswordViewModel =
                    viewModel(factory = accountFactory)
                ChangePasswordScreen(
                    viewModel = changePasswordViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // ========== NOTIFICATION PREFERENCES ==========
        composable(NavigationRoutes.NOTIFICATION_PREFERENCES) {
            RequireAuth(navController = navController) {
                val notificationPreferencesViewModel: NotificationPreferencesViewModel =
                    viewModel(factory = accountFactory)
                NotificationPreferencesScreen(
                    viewModel = notificationPreferencesViewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // ========== BLOCKED ACCOUNTS ==========
        composable(NavigationRoutes.BLOCKED_ACCOUNTS) {
            RequireAuth(navController = navController) {
                val blockedAccountsViewModel: BlockedAccountsViewModel =
                    viewModel(factory = accountFactory)
                BlockedAccountsScreen(
                    viewModel = blockedAccountsViewModel,
                    onBack = { navController.popBackStack() },
                    onUserClick = { userId ->
                        navController.navigate(NavigationRoutes.otherProfileRoute(userId))
                    }
                )
            }
        }

        // ========== MY LISTS ==========
        composable(NavigationRoutes.MY_LISTS) {
            RequireAuth(navController = navController) {
                val myListsViewModel: MyListsViewModel = viewModel(factory = accountFactory)
                MyListsScreen(
                    viewModel = myListsViewModel,
                    onBack = { navController.popBackStack() },
                    onListClick = { listId ->
                        navController.navigate("settings/lists/$listId")
                    }
                )
            }
        }

        // ========== LIST DETAIL ==========
        composable(
            route = NavigationRoutes.LIST_DETAIL,
            arguments = listOf(navArgument("listId") { type = NavType.IntType })
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val listId = backStackEntry.arguments?.getInt("listId") ?: 0
                val listDetailViewModel: com.example.filmversefe.ui.viewmodel.ListDetailViewModel =
                    viewModel()
                ListDetailScreen(
                    listId = listId,
                    viewModel = listDetailViewModel,
                    onBack = { navController.popBackStack() },
                    onFilmClick = { filmId -> navController.navigate("detail/$filmId") }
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

        // ========== CINEMA PICKER ==========
        composable(
            route = NavigationRoutes.CINEMA_PICKER,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType },
                navArgument("providerId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                val providerId = backStackEntry.arguments?.getInt("providerId") ?: 0
                val cinemaPickerViewModel: CinemaPickerViewModel = viewModel(factory = ticketingFactory)

                CinemaPickerScreen(
                    viewModel = cinemaPickerViewModel,
                    filmId = filmId,
                    providerId = providerId,
                    providerName = "Studio Location",
                    onBackClick = { navController.popBackStack() },
                    onCinemaSelected = { cinema ->
                        navController.navigate(
                            NavigationRoutes.showtimePickerRoute(
                                filmId = filmId,
                                cinemaId = cinema.id,
                                cinemaName = cinema.name,
                                filmTitle = ""
                            )
                        )
                    }
                )
            }
        }

        // ========== SHOWTIME PICKER ==========
        composable(
            route = NavigationRoutes.SHOWTIME_PICKER,
            arguments = listOf(
                navArgument("filmId") { type = NavType.StringType },
                navArgument("cinemaId") { type = NavType.IntType },
                navArgument("cinemaName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                val cinemaId = backStackEntry.arguments?.getInt("cinemaId") ?: 0
                val cinemaName = Uri.decode(backStackEntry.arguments?.getString("cinemaName") ?: "")
                val showtimePickerViewModel: ShowtimePickerViewModel = viewModel(factory = ticketingFactory)

                ShowtimePickerScreen(
                    viewModel = showtimePickerViewModel,
                    filmId = filmId,
                    cinemaId = cinemaId,
                    cinemaName = cinemaName,
                    filmTitle = "",
                    onBackClick = { navController.popBackStack() },
                    onShowtimeSelected = { showtime ->
                        navController.navigate(
                            NavigationRoutes.seatPickerRoute(
                                showtimeId = showtime.id,
                                cinemaName = cinemaName,
                                filmTitle = showtimePickerViewModel.film?.title.orEmpty(),
                                startTime = showtime.startTime.take(16)
                            )
                        )
                    }
                )
            }
        }

        // ========== SEAT PICKER ==========
        composable(
            route = NavigationRoutes.SEAT_PICKER,
            arguments = listOf(
                navArgument("showtimeId") { type = NavType.IntType },
                navArgument("cinemaName") { type = NavType.StringType },
                navArgument("filmTitle") { type = NavType.StringType },
                navArgument("startTime") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val showtimeId = backStackEntry.arguments?.getInt("showtimeId") ?: 0
                val cinemaName = Uri.decode(backStackEntry.arguments?.getString("cinemaName") ?: "")
                val filmTitle = Uri.decode(backStackEntry.arguments?.getString("filmTitle") ?: "")
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime") ?: "")
                val seatPickerViewModel: SeatPickerViewModel = viewModel(factory = ticketingFactory)

                SeatPickerScreen(
                    viewModel = seatPickerViewModel,
                    showtimeId = showtimeId,
                    cinemaName = cinemaName,
                    filmTitle = filmTitle,
                    startTime = startTime,
                    onBackClick = { navController.popBackStack() },
                    onContinue = { seatIds, price ->
                        navController.navigate(
                            NavigationRoutes.bookingSummaryRoute(
                                showtimeId = showtimeId,
                                seatIds = seatIds,
                                cinemaName = cinemaName,
                                filmTitle = filmTitle,
                                startTime = startTime,
                                filmId = "",
                                price = price
                            )
                        )
                    }
                )
            }
        }

        // ========== BOOKING SUMMARY ==========
        composable(
            route = NavigationRoutes.BOOKING_SUMMARY,
            arguments = listOf(
                navArgument("showtimeId") { type = NavType.IntType },
                navArgument("seatIds") { type = NavType.StringType },
                navArgument("cinemaName") { type = NavType.StringType },
                navArgument("filmTitle") { type = NavType.StringType },
                navArgument("startTime") { type = NavType.StringType },
                navArgument("filmId") { type = NavType.StringType },
                navArgument("price") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val showtimeId = backStackEntry.arguments?.getInt("showtimeId") ?: 0
                val seatIdsStr = backStackEntry.arguments?.getString("seatIds") ?: ""
                val seatIds = seatIdsStr.split(",").mapNotNull { it.toIntOrNull() }
                val cinemaName = Uri.decode(backStackEntry.arguments?.getString("cinemaName") ?: "")
                val filmTitle = Uri.decode(backStackEntry.arguments?.getString("filmTitle") ?: "")
                val startTime = Uri.decode(backStackEntry.arguments?.getString("startTime") ?: "")
                val filmId = backStackEntry.arguments?.getString("filmId") ?: ""
                val price = backStackEntry.arguments?.getLong("price") ?: 0L
                val bookingSummaryViewModel: BookingSummaryViewModel = viewModel(factory = ticketingFactory)

                BookingSummaryScreen(
                    viewModel = bookingSummaryViewModel,
                    showtimeId = showtimeId,
                    seatIds = seatIds,
                    price = price,
                    cinemaName = cinemaName,
                    filmTitle = filmTitle,
                    startTime = startTime,
                    filmId = filmId,
                    onBackClick = { navController.popBackStack() },
                    onBookingCreated = { bookingId, redirectUrl ->
                        navController.navigate(
                            NavigationRoutes.bookingStatusRoute(bookingId, redirectUrl)
                        ) {
                            // Hapus summary dari back stack agar user tidak kembali ke sini
                            popUpTo(NavigationRoutes.BOOKING_SUMMARY) { inclusive = true }
                        }
                    }
                )
            }
        }

        // ========== BOOKING STATUS ==========
        composable(
            route = NavigationRoutes.BOOKING_STATUS,
            arguments = listOf(
                navArgument("bookingId") { type = NavType.IntType },
                navArgument("redirectUrl") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                val redirectUrl = Uri.decode(backStackEntry.arguments?.getString("redirectUrl") ?: "")
                val bookingStatusViewModel: BookingStatusViewModel = viewModel(factory = ticketingFactory)

                BookingStatusScreen(
                    viewModel = bookingStatusViewModel,
                    bookingId = bookingId,
                    redirectUrl = redirectUrl,
                    onBackToHome = {
                        navController.navigate(NavigationRoutes.MAIN) {
                            popUpTo(0) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // ========== E-TICKET ==========
        composable(
            route = NavigationRoutes.ETICKET,
            arguments = listOf(
                navArgument("bookingId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            RequireAuth(navController = navController) {
                val bookingId = backStackEntry.arguments?.getInt("bookingId") ?: 0
                val eticketViewModel: BookingStatusViewModel = viewModel(factory = ticketingFactory)
                val context = LocalContext.current

                ETicketScreen(
                    viewModel = eticketViewModel,
                    bookingId = bookingId,
                    onBackClick = { navController.popBackStack() },
                    onShareClick = { ticketDetails ->
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, ticketDetails)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "Bagikan E-Ticket")
                        context.startActivity(shareIntent)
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
