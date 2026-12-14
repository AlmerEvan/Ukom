<?php

use Illuminate\Support\Facades\Route;
use App\Http\Controllers\Admin\AdminAuthController;
use App\Http\Controllers\Admin\DashboardController;
use App\Http\Controllers\Admin\TitleController;
use App\Http\Controllers\Admin\FeaturedController;
use App\Http\Controllers\Admin\FilmSubmissionController;
use App\Http\Controllers\Admin\CinemaCatalogController;
use App\Http\Controllers\Admin\GenreController;
use App\Http\Controllers\Admin\PersonController;
use App\Http\Controllers\Admin\UserController;
use App\Http\Controllers\Admin\CinemaApplicationController;
use App\Http\Controllers\Admin\ReviewController;
use App\Http\Controllers\Admin\CommentController;
use App\Http\Controllers\Admin\CustomListController;
use App\Http\Controllers\Admin\TicketController;
use App\Http\Controllers\Admin\RefundController;
use App\Http\Controllers\Admin\AnnouncementController;
use App\Http\Controllers\Admin\BookingController;
use App\Http\Controllers\Admin\CinemaController;
use App\Http\Controllers\Admin\SocialController;
use App\Http\Controllers\Admin\UserReportController;

/*
|--------------------------------------------------------------------------
| Web Routes
|--------------------------------------------------------------------------
*/

Route::get('/captcha/{flow}', function (string $flow) {
    abort_unless(in_array($flow, ['login', 'register', 'cinema-owner'], true), 404);

    return response()
        ->view('captcha', [
            'siteKey' => config('services.turnstile.site_key'),
            'action' => str_replace('-', '_', $flow),
        ])
        ->header('Cache-Control', 'no-store, private');
})->name('captcha.widget');

// Root URL redirects to Admin Login
Route::get('/', function () {
    return redirect()->route('admin.login');
});

// Admin Authentication Routes
Route::prefix('admin')->name('admin.')->group(function () {
    Route::get('/login', [AdminAuthController::class, 'showLogin'])->name('login');
    Route::post('/login', [AdminAuthController::class, 'login'])->name('login.submit');
    Route::post('/logout', [AdminAuthController::class, 'logout'])->name('logout');

    // Protected Admin Routes
    Route::middleware('admin.auth')->group(function () {
        Route::get('/dashboard', [DashboardController::class, 'index'])->name('dashboard');

        // Titles Management (Movies, Series, Animations)
        Route::resource('titles', TitleController::class);

        // Featured, Trending & Top 10 Curation
        Route::get('/featured', [FeaturedController::class, 'index'])->name('featured.index');
        Route::post('/featured/{id}/toggle-trending', [FeaturedController::class, 'toggleTrending'])->name('featured.toggle-trending');
        Route::post('/featured/replace-status', [FeaturedController::class, 'replaceStatus'])->name('featured.replace-status');

        // Genres Management
        Route::resource('genres', GenreController::class);

        // People (Cast & Crew) Management
        Route::resource('people', PersonController::class);

        // Streaming Providers & Cinemas

        // Registered Users
        Route::get('/users', [UserController::class, 'index'])->name('users.index');
        Route::get('/users/{id}', [UserController::class, 'show'])->name('users.show');
        Route::post('/users/{id}/toggle-status', [UserController::class, 'toggleStatus'])->name('users.toggle-status');
        Route::delete('/users/{id}', [UserController::class, 'destroy'])->name('users.destroy');

        // Cinema Applications Management
        Route::get('/cinema-applications', [CinemaApplicationController::class, 'index'])->name('cinema-applications.index');
        Route::get('/cinema-applications/{id}', [CinemaApplicationController::class, 'show'])->name('cinema-applications.show');
        Route::post('/cinema-applications/{id}/approve', [CinemaApplicationController::class, 'approve'])->name('cinema-applications.approve');
        Route::post('/cinema-applications/{id}/reject', [CinemaApplicationController::class, 'reject'])->name('cinema-applications.reject');

        // Film Submissions Management
        Route::get('/film-submissions', [FilmSubmissionController::class, 'index'])->name('film-submissions.index');
        Route::get('/film-submissions/{id}', [FilmSubmissionController::class, 'show'])->name('film-submissions.show');
        Route::post('/film-submissions/{id}/approve', [FilmSubmissionController::class, 'approve'])->name('film-submissions.approve');
        Route::post('/film-submissions/{id}/reject', [FilmSubmissionController::class, 'reject'])->name('film-submissions.reject');
        Route::post('/film-submissions/{id}/approve-removal', [FilmSubmissionController::class, 'approveRemoval'])->name('film-submissions.approve-removal');
        Route::post('/film-submissions/{id}/reject-removal', [FilmSubmissionController::class, 'rejectRemoval'])->name('film-submissions.reject-removal');

        // Films in Cinema: verifikasi film baru, tampil/tarik dari In Cinema, gabung duplikat
        Route::get('/cinema-catalog', [CinemaCatalogController::class, 'index'])->name('cinema-catalog.index');
        Route::post('/cinema-catalog/{id}/verify', [CinemaCatalogController::class, 'verify'])->name('cinema-catalog.verify');
        Route::post('/cinema-catalog/{id}/toggle-status', [CinemaCatalogController::class, 'toggleStatus'])->name('cinema-catalog.toggle-status');
        Route::post('/cinema-catalog/{id}/merge', [CinemaCatalogController::class, 'merge'])->name('cinema-catalog.merge');
        Route::post('/cinema-catalog/removal/{submissionId}/approve', [CinemaCatalogController::class, 'approveRemoval'])->name('cinema-catalog.removal.approve');
        Route::post('/cinema-catalog/removal/{submissionId}/reject', [CinemaCatalogController::class, 'rejectRemoval'])->name('cinema-catalog.removal.reject');

        // Review moderation (mobile app user reviews)
        Route::get('/reviews', [ReviewController::class, 'index'])->name('reviews.index');
        Route::post('/reviews/{id}/toggle-visibility', [ReviewController::class, 'toggleVisibility'])->name('reviews.toggle-visibility');
        Route::delete('/reviews/{id}', [ReviewController::class, 'destroy'])->name('reviews.destroy');

        // Comment moderation (review comments & custom list comments from the app)
        Route::get('/comments', [CommentController::class, 'index'])->name('comments.index');
        Route::delete('/comments/{type}/{id}', [CommentController::class, 'destroy'])->name('comments.destroy');

        // Custom lists created by mobile app users (public lists + reports)
        Route::get('/lists', [CustomListController::class, 'index'])->name('lists.index');
        Route::get('/lists/{id}', [CustomListController::class, 'show'])->name('lists.show');
        Route::delete('/lists/{id}', [CustomListController::class, 'destroy'])->name('lists.destroy');
        Route::delete('/lists/{id}/reports', [CustomListController::class, 'dismissReports'])->name('lists.reports.dismiss');

        // E-tickets issued from mobile app bookings
        Route::get('/tickets', [TicketController::class, 'index'])->name('tickets.index');

        // Refund requests queue (approve / reject reuses booking endpoints)
        Route::get('/refunds', [RefundController::class, 'index'])->name('refunds.index');

        // Announcements (broadcast to mobile app notifications)
        Route::get('/announcements', [AnnouncementController::class, 'index'])->name('announcements.index');
        Route::get('/announcements/create', [AnnouncementController::class, 'create'])->name('announcements.create');
        Route::post('/announcements', [AnnouncementController::class, 'store'])->name('announcements.store');
        Route::get('/announcements/{id}', [AnnouncementController::class, 'show'])->name('announcements.show');
        Route::delete('/announcements/{id}', [AnnouncementController::class, 'destroy'])->name('announcements.destroy');

        // Bookings, payments & e-tickets (mobile app transactions)
        Route::get('/bookings', [BookingController::class, 'index'])->name('bookings.index');
        Route::get('/bookings/{id}', [BookingController::class, 'show'])->name('bookings.show');
        Route::post('/bookings/{id}/cancel', [BookingController::class, 'cancel'])->name('bookings.cancel');
        Route::post('/bookings/{id}/cancel-ticket', [BookingController::class, 'cancelTicket'])->name('bookings.cancel-ticket');
        Route::post('/bookings/{id}/refund/approve', [BookingController::class, 'approveRefund'])->name('bookings.refund.approve');
        Route::post('/bookings/{id}/refund/reject', [BookingController::class, 'rejectRefund'])->name('bookings.refund.reject');

        // Cinemas & studios (live ticketing data used by the mobile app)
        Route::get('/cinemas', [CinemaController::class, 'index'])->name('cinemas.index');
        Route::get('/cinemas/{id}', [CinemaController::class, 'show'])->name('cinemas.show');
        Route::delete('/cinemas/{id}', [CinemaController::class, 'destroy'])->name('cinemas.destroy');

        // User reports moderation (Report user in the mobile app)
        Route::get('/reports', [UserReportController::class, 'index'])->name('reports.index');
        Route::post('/reports/{id}/block-user', [UserReportController::class, 'blockUser'])->name('reports.block-user');
        Route::post('/reports/{id}/dismiss', [UserReportController::class, 'dismiss'])->name('reports.dismiss');
        Route::post('/reports/{id}/reopen', [UserReportController::class, 'reopen'])->name('reports.reopen');
        Route::delete('/reports/{id}', [UserReportController::class, 'destroy'])->name('reports.destroy');

        // Social graph (private accounts, pending follow requests, blocked pairs)
        Route::get('/social', [SocialController::class, 'index'])->name('social.index');
        Route::post('/social/requests/{id}/accept', [SocialController::class, 'accept'])->name('social.accept');
        Route::post('/social/requests/{id}/decline', [SocialController::class, 'decline'])->name('social.decline');
        Route::post('/social/blocks/{id}/unblock', [SocialController::class, 'unblock'])->name('social.unblock');

    });
});
