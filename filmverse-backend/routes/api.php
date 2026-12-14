<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Api\ApiAuthController;
use App\Http\Controllers\Api\BookingApiController;
use App\Http\Controllers\Api\CinemaApiController;
use App\Http\Controllers\Api\CinemaOwnerController;
use App\Http\Controllers\Api\FilmApiController;
use App\Http\Controllers\Api\FilmSubmissionApiController;
use App\Http\Controllers\Api\MidtransWebhookController;
use App\Http\Controllers\Api\NotificationApiController;
use App\Http\Controllers\Api\ReviewApiController;
use App\Http\Controllers\Api\SocialApiController;
use App\Http\Controllers\Api\TicketApiController;

/*
|--------------------------------------------------------------------------
| API Routes
|--------------------------------------------------------------------------
*/

// Auth Routes (Public)
Route::prefix('auth')->group(function () {
    Route::post('/register-otp', [ApiAuthController::class, 'registerOtp']);
    Route::post('/verify-otp', [ApiAuthController::class, 'verifyOtp']);
    Route::post('/resend-otp', [ApiAuthController::class, 'resendOtp']);
    Route::post('/forgot-password', [ApiAuthController::class, 'forgotPassword']);
    Route::post('/verify-reset-otp', [ApiAuthController::class, 'verifyResetOtp']);
    Route::post('/reset-password', [ApiAuthController::class, 'resetPassword']);
    Route::post('/login', [ApiAuthController::class, 'login']);
    Route::post('/register/cinema-owner', [ApiAuthController::class, 'registerCinemaOwner']);
    Route::post('/google', [ApiAuthController::class, 'googleLogin']);

    // Protected Auth Routes
    Route::middleware('api.auth')->group(function () {
        Route::get('/me', [ApiAuthController::class, 'me']);
        Route::post('/profile', [ApiAuthController::class, 'updateProfile']);
        Route::post('/change-password', [\App\Http\Controllers\Api\AccountApiController::class, 'changePassword']);
        Route::post('/delete-account', [\App\Http\Controllers\Api\AccountApiController::class, 'deleteAccount']);
        Route::post('/logout', [ApiAuthController::class, 'logout']);
    });
});

// Film Catalog Routes (Optional Auth so user's bookmark state is included)
Route::middleware('api.auth:false')->group(function () {
    Route::get('/films', [FilmApiController::class, 'index']);
    Route::get('/genres', [FilmApiController::class, 'genres']);
    Route::get('/countries', [FilmApiController::class, 'countries']);
    Route::get('/films/search', [FilmApiController::class, 'search']);
    Route::get('/people/search', [FilmApiController::class, 'searchPeople']);
    Route::get('/users/search', [SocialApiController::class, 'searchUsers']);
    Route::get('/films/favorites', [FilmApiController::class, 'favorites']);
    Route::get('/films/watchlist', [FilmApiController::class, 'watchlist']);
    Route::get('/films/watched', [FilmApiController::class, 'watched']);
    Route::get('/films/in-cinema', [FilmApiController::class, 'inCinema']);
    Route::get('/films/coming-soon', [FilmApiController::class, 'comingSoon']);
    Route::get('/films/{id}', [FilmApiController::class, 'show']);
    Route::get('/films/{id}/related', [FilmApiController::class, 'related']);
    Route::get('/films/{id}/similar', [FilmApiController::class, 'similar']);
    Route::get('/people/{personId}/films', [FilmApiController::class, 'personFilms']);
    Route::match(['get', 'post'], '/films/{id}/favorite', [FilmApiController::class, 'toggleFavorite']);
    Route::match(['get', 'post'], '/films/{id}/watchlist', [FilmApiController::class, 'toggleWatchlist']);
    Route::match(['get', 'post'], '/films/{id}/watched', [FilmApiController::class, 'toggleWatched']);
    Route::match(['get', 'post'], '/films/{id}/remind', [FilmApiController::class, 'toggleRemind']);
    Route::get('/films/{id}/reviews', [ReviewApiController::class, 'index']);
    Route::post('/films/{id}/reviews', [ReviewApiController::class, 'store'])->middleware('api.auth:true');
    Route::delete('/films/{id}/reviews', [ReviewApiController::class, 'destroy'])->middleware('api.auth:true');
    Route::get('/reviews/{id}/comments',   [ReviewApiController::class, 'comments']);
    Route::post('/reviews/{id}/comments',  [ReviewApiController::class, 'addComment'])->middleware('api.auth:true');
    Route::delete('/reviews/{id}/comments/{commentId}', [ReviewApiController::class, 'deleteComment'])->middleware('api.auth:true');
    Route::post('/reviews/{id}/like',    [ReviewApiController::class, 'toggleLike'])->middleware('api.auth:true');
    Route::get('/user/reviews',          [ReviewApiController::class, 'userReviews'])->middleware('api.auth:true');

    // Notifications Routes
    Route::get('/notifications',                [NotificationApiController::class, 'index'])->middleware('api.auth:true');
    Route::get('/notifications/unread-count',   [NotificationApiController::class, 'unreadCount'])->middleware('api.auth:true');
    Route::post('/notifications/{id}/read',     [NotificationApiController::class, 'markAsRead'])->middleware('api.auth:true');
    Route::post('/notifications/mark-all-read', [NotificationApiController::class, 'markAllAsRead'])->middleware('api.auth:true');
    Route::delete('/notifications/{id}',        [NotificationApiController::class, 'destroy'])->middleware('api.auth:true');
    Route::delete('/notifications',             [NotificationApiController::class, 'deleteAll'])->middleware('api.auth:true');
    Route::post('/notifications/delete-all',    [NotificationApiController::class, 'deleteAll'])->middleware('api.auth:true');

    // Social Routes (Following, Followers, Other User Profile, Block, Report)
    Route::get('/users/{userId}/profile',   [SocialApiController::class, 'profile']);
    Route::get('/user/following',           [SocialApiController::class, 'following']);    Route::get('/users/{userId}/following', [SocialApiController::class, 'following']);
    Route::get('/user/followers',           [SocialApiController::class, 'followers']);
    Route::get('/users/{userId}/followers', [SocialApiController::class, 'followers']);
    Route::post('/users/{userId}/follow',   [SocialApiController::class, 'follow'])->middleware('api.auth:true');
    Route::post('/users/{userId}/unfollow', [SocialApiController::class, 'unfollow'])->middleware('api.auth:true');

    // Permintaan follow (akun private)
    Route::get('/user/follow-requests',             [SocialApiController::class, 'followRequests'])->middleware('api.auth:true');
    Route::post('/user/follow-requests/{userId}',   [SocialApiController::class, 'respondFollowRequest'])->middleware('api.auth:true');
    Route::post('/users/{userId}/block',    [SocialApiController::class, 'block'])->middleware('api.auth:true');
    Route::get('/user/blocked',             [SocialApiController::class, 'blockedUsers'])->middleware('api.auth:true');
    Route::delete('/users/{userId}/block',  [SocialApiController::class, 'unblock'])->middleware('api.auth:true');
    Route::post('/users/{userId}/report',   [SocialApiController::class, 'report'])->middleware('api.auth:true');

    // Preferensi notifikasi
    Route::get('/user/notification-preferences', [\App\Http\Controllers\Api\NotificationPreferenceApiController::class, 'index'])->middleware('api.auth:true');
    Route::put('/user/notification-preferences', [\App\Http\Controllers\Api\NotificationPreferenceApiController::class, 'update'])->middleware('api.auth:true');

    // Diary / aktivitas user
    Route::get('/user/activity', [\App\Http\Controllers\Api\UserActivityApiController::class, 'index'])->middleware('api.auth:true');
    Route::get('/user/stats',    [\App\Http\Controllers\Api\UserActivityApiController::class, 'stats'])->middleware('api.auth:true');

    // Custom lists
    Route::get('/user/lists',                          [\App\Http\Controllers\Api\CustomListApiController::class, 'index'])->middleware('api.auth:true');
    Route::post('/user/lists',                         [\App\Http\Controllers\Api\CustomListApiController::class, 'store'])->middleware('api.auth:true');
    Route::get('/users/{userId}/lists',                [\App\Http\Controllers\Api\CustomListApiController::class, 'userLists']);
    Route::post('/lists/{id}/like',                    [\App\Http\Controllers\Api\CustomListApiController::class, 'toggleLike'])->middleware('api.auth:true');
    Route::put('/user/lists/{id}',                     [\App\Http\Controllers\Api\CustomListApiController::class, 'update'])->middleware('api.auth:true');
    Route::delete('/user/lists/{id}',                  [\App\Http\Controllers\Api\CustomListApiController::class, 'destroy'])->middleware('api.auth:true');
    Route::post('/user/lists/{id}/items',              [\App\Http\Controllers\Api\CustomListApiController::class, 'addItem'])->middleware('api.auth:true');
    Route::delete('/user/lists/{id}/items/{titleId}',  [\App\Http\Controllers\Api\CustomListApiController::class, 'removeItem'])->middleware('api.auth:true');
    Route::get('/lists/search',                        [\App\Http\Controllers\Api\CustomListApiController::class, 'search']);
    Route::get('/lists/{id}/comments',                 [\App\Http\Controllers\Api\CustomListApiController::class, 'comments']);
    Route::post('/lists/{id}/comments',                [\App\Http\Controllers\Api\CustomListApiController::class, 'addComment'])->middleware('api.auth:true');
    Route::delete('/lists/{id}/comments/{commentId}',  [\App\Http\Controllers\Api\CustomListApiController::class, 'deleteComment'])->middleware('api.auth:true');
    Route::post('/lists/{id}/report',                  [\App\Http\Controllers\Api\CustomListApiController::class, 'report'])->middleware('api.auth:true');
    Route::get('/lists/{id}',                          [\App\Http\Controllers\Api\CustomListApiController::class, 'show']);

    // Report review
    Route::post('/reviews/{id}/report', [ReviewApiController::class, 'report'])->middleware('api.auth:true');
});

// Ticketing Routes (semua wajib autentikasi)
Route::middleware('api.auth')->group(function () {
    Route::get('/films/{id}/cinemas',    [CinemaApiController::class, 'cinemas']);
    Route::get('/films/{id}/showtimes',  [CinemaApiController::class, 'showtimes']);
    Route::get('/showtimes/{id}/seats',  [CinemaApiController::class, 'seats']);

    Route::post('/bookings',             [BookingApiController::class, 'store']);
    Route::get('/bookings',              [BookingApiController::class, 'index']);
    Route::get('/bookings/{id}',         [BookingApiController::class, 'show']);
    Route::post('/bookings/{id}/cancel', [BookingApiController::class, 'cancel']);
    Route::post('/bookings/{id}/refund-request', [BookingApiController::class, 'refundRequest']);
    Route::get('/tickets',               [TicketApiController::class, 'index']);
});

// Midtrans Webhook — tanpa auth, verifikasi signature internal
Route::post('/payments/midtrans/notification', [MidtransWebhookController::class, 'handle']);

// Cinema Owner Routes
Route::middleware(['api.auth', 'role:cinema_owner'])
    ->prefix('owner')
    ->group(function () {
        // Bioskop
        Route::get('/cinema', [CinemaOwnerController::class, 'getCinema']);
        Route::put('/cinema', [CinemaOwnerController::class, 'updateCinema']);
        Route::post('/cinema', [CinemaOwnerController::class, 'updateCinema']);

        // Studio
        Route::get('/studios', [CinemaOwnerController::class, 'getStudios']);
        Route::post('/studios', [CinemaOwnerController::class, 'storeStudio']);
        Route::put('/studios/{id}', [CinemaOwnerController::class, 'updateStudio']);
        Route::delete('/studios/{id}', [CinemaOwnerController::class, 'destroyStudio']);

        // Kursi
        Route::post('/studios/{studioId}/seats/generate', [CinemaOwnerController::class, 'generateSeats']);
        Route::get('/studios/{studioId}/seats', [CinemaOwnerController::class, 'getSeats']);

        // Showtime
        Route::get('/showtimes', [CinemaOwnerController::class, 'getShowtimes']);
        Route::post('/showtimes', [CinemaOwnerController::class, 'storeShowtime']);
        Route::post('/showtimes/bulk', [CinemaOwnerController::class, 'bulkShowtimes']);
        Route::put('/showtimes/{id}', [CinemaOwnerController::class, 'updateShowtime']);
        Route::delete('/showtimes/{id}', [CinemaOwnerController::class, 'destroyShowtime']);

        // Laporan Penjualan
        Route::get('/reports/sales', [CinemaOwnerController::class, 'getSalesReport']);
        Route::get('/sales/export', [CinemaOwnerController::class, 'exportSales']);

        // Film Submission — form-data dan catalog HARUS sebelum {id}
        Route::get('/films/form-data', [FilmSubmissionApiController::class, 'formData']);
        Route::get('/films/catalog',  [FilmSubmissionApiController::class, 'catalog']);
        Route::get('/films',          [FilmSubmissionApiController::class, 'index']);
        Route::post('/films',         [FilmSubmissionApiController::class, 'store']);
        Route::delete('/films/{id}',  [FilmSubmissionApiController::class, 'requestRemoval']);
    });

