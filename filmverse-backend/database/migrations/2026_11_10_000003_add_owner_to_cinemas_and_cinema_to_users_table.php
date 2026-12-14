<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::table('cinemas', function (Blueprint $table) {
            if (!Schema::hasColumn('cinemas', 'owner_id')) {
                $table->string('owner_id')->nullable()->after('provider_id');
                $table->foreign('owner_id')->references('id')->on('users')->nullOnDelete();
            }
            if (!Schema::hasColumn('cinemas', 'phone')) {
                $table->string('phone')->nullable()->after('address');
            }
            if (!Schema::hasColumn('cinemas', 'photo_url')) {
                $table->string('photo_url')->nullable()->after('phone');
            }
            // Allow provider_id to be nullable for independently registered cinemas
            $table->unsignedBigInteger('provider_id')->nullable()->change();
        });

        Schema::table('users', function (Blueprint $table) {
            if (!Schema::hasColumn('users', 'cinema_id')) {
                $table->unsignedBigInteger('cinema_id')->nullable()->after('is_active');
                $table->foreign('cinema_id')->references('id')->on('cinemas')->nullOnDelete();
            }
        });
    }

    public function down(): void
    {
        Schema::table('users', function (Blueprint $table) {
            if (Schema::hasColumn('users', 'cinema_id')) {
                $table->dropForeign(['cinema_id']);
                $table->dropColumn('cinema_id');
            }
        });

        Schema::table('cinemas', function (Blueprint $table) {
            if (Schema::hasColumn('cinemas', 'owner_id')) {
                $table->dropForeign(['owner_id']);
                $table->dropColumn('owner_id');
            }
            if (Schema::hasColumn('cinemas', 'phone')) {
                $table->dropColumn('phone');
            }
            if (Schema::hasColumn('cinemas', 'photo_url')) {
                $table->dropColumn('photo_url');
            }
        });
    }
};
