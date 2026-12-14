<?php

namespace App\Models;

use Database\Factories\UserFactory;
use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Foundation\Auth\User as Authenticatable;
use Illuminate\Notifications\Notifiable;
use Illuminate\Database\Eloquent\Relations\HasMany;
use Illuminate\Database\Eloquent\Relations\HasOne;
use Illuminate\Database\Eloquent\Relations\BelongsTo;
use Illuminate\Support\Str;

class User extends Authenticatable
{
    /** @use HasFactory<UserFactory> */
    use HasFactory, Notifiable;

    public $incrementing = false;
    protected $keyType = 'string';

    protected static function booted(): void
    {
        static::creating(function (User $user) {
            if (empty($user->id)) {
                $user->id = (string) Str::uuid();
            }
        });
    }

    protected $fillable = [
        'id',
        'name',
        'email',
        'password',
        'avatar_url',
        'status',
        'bio',
        'registered_at',
        'last_login_at',
        'email_verified_at',
        'is_admin',
        'provider',
        'provider_id',
        'is_verified',
        'role',
        'is_active',
        'cinema_id',
        'profile_visibility',
    ];

    protected $hidden = [
        'password',
        'remember_token',
    ];

    protected function casts(): array
    {
        return [
            'email_verified_at' => 'datetime',
            'registered_at' => 'datetime',
            'last_login_at' => 'datetime',
            'password' => 'hashed',
            'is_admin' => 'boolean',
            'is_verified' => 'boolean',
            'is_active' => 'boolean',
        ];
    }

    public function isAdmin(): bool
    {
        return $this->role === 'admin';
    }

    public function isCinemaOwner(): bool
    {
        return $this->role === 'cinema_owner';
    }

    public function isUser(): bool
    {
        return $this->role === 'user';
    }

    public function cinemaApplication(): HasOne
    {
        return $this->hasOne(CinemaApplication::class);
    }

    public function cinema(): BelongsTo
    {
        return $this->belongsTo(Cinema::class);
    }

    public function canAccessPanel($panel = null): bool
    {
        return $this->role === 'admin' && (bool) $this->is_active;
    }

    public function activities(): HasMany
    {
        return $this->hasMany(Activity::class, 'user_id');
    }

    public function favorites(): HasMany
    {
        return $this->hasMany(Activity::class, 'user_id')->where('type', 'favorite');
    }

    public function watchlists(): HasMany
    {
        return $this->hasMany(Activity::class, 'user_id')->where('type', 'watchlist');
    }

    public function reviews(): HasMany
    {
        return $this->hasMany(Review::class, 'user_id');
    }

    public function watchedFilms(): HasMany
    {
        return $this->hasMany(WatchedFilm::class, 'user_id');
    }

    public function apiTokens(): HasMany
    {
        return $this->hasMany(ApiToken::class, 'user_id');
    }

    public function bookings(): HasMany
    {
        return $this->hasMany(Booking::class, 'user_id');
    }

    public function notifications(): HasMany
    {
        return $this->hasMany(Notification::class, 'user_id');
    }

    public function reviewLikes(): HasMany
    {
        return $this->hasMany(ReviewLike::class, 'user_id');
    }

    /**
     * Rows where this user is being followed (private accounts use the
     * upcoming "pending" state for follow requests).
     */
    public function followers(): HasMany
    {
        return $this->hasMany(UserFollow::class, 'following_id');
    }

    /**
     * Rows where this user follows someone else.
     */
    public function following(): HasMany
    {
        return $this->hasMany(UserFollow::class, 'follower_id');
    }

    public function createToken(string $name = 'mobile_app'): string
    {
        $plain = bin2hex(random_bytes(32));
        try {
            if (!\Illuminate\Support\Facades\Schema::hasTable('api_tokens')) {
                \Illuminate\Support\Facades\Schema::create('api_tokens', function (\Illuminate\Database\Schema\Blueprint $table) {
                    $table->id();
                    $table->string('user_id');
                    $table->string('name')->default('mobile_app');
                    $table->string('token', 64)->unique();
                    $table->timestamp('last_used_at')->nullable();
                    $table->timestamp('expires_at')->nullable();
                    $table->timestamps();
                    $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                });
            }
            $this->apiTokens()->create([
                'name' => $name,
                'token' => hash('sha256', $plain),
                'expires_at' => now()->addDays(30),
            ]);
        } catch (\Throwable $e) {
            \Illuminate\Support\Facades\Log::warning('apiTokens create warning: ' . $e->getMessage());
        }
        return $plain;
    }
}
