<?php

namespace App\Providers;

use Illuminate\Support\ServiceProvider;
use App\Repositories\Contracts\TitleRepositoryInterface;
use App\Repositories\Contracts\GenreRepositoryInterface;
use App\Repositories\Contracts\PersonRepositoryInterface;
use App\Repositories\Contracts\ProviderRepositoryInterface;
use App\Repositories\Contracts\UserRepositoryInterface;
use App\Repositories\Contracts\ActivityRepositoryInterface;
use App\Repositories\Contracts\DashboardRepositoryInterface;

use App\Repositories\Eloquent\EloquentTitleRepository;
use App\Repositories\Eloquent\EloquentGenreRepository;
use App\Repositories\Eloquent\EloquentPersonRepository;
use App\Repositories\Eloquent\EloquentProviderRepository;
use App\Repositories\Eloquent\EloquentUserRepository;
use App\Repositories\Eloquent\EloquentActivityRepository;
use App\Repositories\Eloquent\EloquentDashboardRepository;

class AppServiceProvider extends ServiceProvider
{
    public function register(): void
    {
        $this->app->singleton(TitleRepositoryInterface::class,    EloquentTitleRepository::class);
        $this->app->singleton(GenreRepositoryInterface::class,    EloquentGenreRepository::class);
        $this->app->singleton(PersonRepositoryInterface::class,   EloquentPersonRepository::class);
        $this->app->singleton(ProviderRepositoryInterface::class, EloquentProviderRepository::class);
        $this->app->singleton(UserRepositoryInterface::class,     EloquentUserRepository::class);
        $this->app->singleton(ActivityRepositoryInterface::class, EloquentActivityRepository::class);
        $this->app->singleton(DashboardRepositoryInterface::class, EloquentDashboardRepository::class);
    }

    public function boot(): void
    {
        \Illuminate\Pagination\Paginator::useTailwind();
    }
}
