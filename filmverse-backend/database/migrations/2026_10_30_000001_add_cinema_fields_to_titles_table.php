<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('titles', function (Blueprint $table): void {
            if (!Schema::hasColumn('titles', 'cinema_status')) {
                $table->string('cinema_status')->nullable()->after('status');
            }
            if (!Schema::hasColumn('titles', 'announced_at')) {
                $table->date('announced_at')->nullable()->after('release_date');
            }
        });
    }

    public function down(): void
    {
        Schema::table('titles', function (Blueprint $table): void {
            if (Schema::hasColumn('titles', 'cinema_status')) {
                $table->dropColumn('cinema_status');
            }
            if (Schema::hasColumn('titles', 'announced_at')) {
                $table->dropColumn('announced_at');
            }
        });
    }
};
