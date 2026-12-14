<?php

namespace App\Http\Controllers\Admin;

use App\Http\Controllers\Controller;
use App\Repositories\Contracts\DashboardRepositoryInterface;

class DashboardController extends Controller
{
    public function __construct(
        protected DashboardRepositoryInterface $dashboardRepo
    ) {}

    public function index()
    {
        $stats = $this->dashboardRepo->getStats();
        $monthlyTrend = $this->dashboardRepo->getMonthlyTrend();
        $categoryDistribution = $this->dashboardRepo->getCategoryDistribution();
        $topGenres = $this->dashboardRepo->getTopGenres();

        return view('admin.dashboard', compact(
            'stats',
            'monthlyTrend',
            'categoryDistribution',
            'topGenres'
        ));
    }
}
