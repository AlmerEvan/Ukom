<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasColumn('titles', 'country')) {
            Schema::table('titles', function (Blueprint $table): void {
                $table->string('country')->nullable()->after('studio');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasColumn('titles', 'country')) {
            Schema::table('titles', function (Blueprint $table): void {
                $table->dropColumn('country');
            });
        }
    }
};
