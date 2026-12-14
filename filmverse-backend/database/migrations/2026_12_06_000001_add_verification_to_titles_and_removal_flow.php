<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

/**
 * Film yang diajukan pemilik bioskop belum tentu lengkap datanya.
 * - titles.is_verified : true = data film sudah diverifikasi admin (boleh tayang / masuk katalog)
 * - titles.verified_at : kapan diverifikasi
 *
 * Permintaan cabut film (film_submissions.removal_status) juga kini
 * menunggu persetujuan admin, bukan langsung disetujui.
 */
return new class extends Migration
{
    public function up(): void
    {
        if (Schema::hasTable('titles')) {
            Schema::table('titles', function (Blueprint $table) {
                if (!Schema::hasColumn('titles', 'is_verified')) {
                    $table->boolean('is_verified')->default(true)->after('is_now_playing');
                }
                if (!Schema::hasColumn('titles', 'verified_at')) {
                    $table->timestamp('verified_at')->nullable()->after('is_verified');
                }
            });

            // Judul yang sudah ada dianggap sudah diverifikasi
            DB::table('titles')->whereNull('verified_at')->update(['verified_at' => now()]);
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('titles')) {
            Schema::table('titles', function (Blueprint $table) {
                if (Schema::hasColumn('titles', 'verified_at')) {
                    $table->dropColumn('verified_at');
                }
                if (Schema::hasColumn('titles', 'is_verified')) {
                    $table->dropColumn('is_verified');
                }
            });
        }
    }
};
