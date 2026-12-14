<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('studios', function (Blueprint $table) {
            if (!Schema::hasColumn('studios', 'capacity')) {
                $table->unsignedInteger('capacity')->nullable()->after('name');
            }
            $table->unsignedTinyInteger('total_rows')->default(0)->change();
            $table->unsignedTinyInteger('total_cols')->default(0)->change();
        });

        Schema::table('showtimes', function (Blueprint $table) {
            if (!Schema::hasColumn('showtimes', 'language')) {
                $table->string('language')->default('SUBTITLE')->after('price');
            }
        });
    }

    public function down(): void
    {
        Schema::table('studios', function (Blueprint $table) {
            if (Schema::hasColumn('studios', 'capacity')) {
                $table->dropColumn('capacity');
            }
        });

        Schema::table('showtimes', function (Blueprint $table) {
            if (Schema::hasColumn('showtimes', 'language')) {
                $table->dropColumn('language');
            }
        });
    }
};
