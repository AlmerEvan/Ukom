<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        $isMysql = DB::getDriverName() === 'mysql';

        if ($isMysql) {
            DB::statement('SET FOREIGN_KEY_CHECKS=0');
        }

        try {
            if (Schema::hasTable('booking_seats')) {
                $isMysql
                    ? DB::table('booking_seats')->truncate()
                    : DB::table('booking_seats')->delete();
            }

            if (Schema::hasTable('tickets')) {
                $isMysql
                    ? DB::table('tickets')->truncate()
                    : DB::table('tickets')->delete();
            }
        } finally {
            if ($isMysql) {
                DB::statement('SET FOREIGN_KEY_CHECKS=1');
            }
        }

        if (!Schema::hasColumn('tickets', 'status')) {
            Schema::table('tickets', function (Blueprint $table) {
                $table->enum('status', ['active', 'expired', 'cancelled'])
                    ->default('active')
                    ->after('qr_payload');
            });
        } elseif ($isMysql) {
            DB::statement(
                "ALTER TABLE tickets MODIFY status ENUM('active', 'expired', 'cancelled') NOT NULL DEFAULT 'active'"
            );
        }
    }

    public function down(): void
    {
        if (Schema::hasColumn('tickets', 'status')) {
            Schema::table('tickets', function (Blueprint $table) {
                $table->dropColumn('status');
            });
        }
    }
};
