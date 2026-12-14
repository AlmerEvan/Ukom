<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Visibilitas profil: "public" atau "private"
        if (Schema::hasTable('users') && !Schema::hasColumn('users', 'profile_visibility')) {
            Schema::table('users', function (Blueprint $table) {
                $table->string('profile_visibility', 16)->default('public')->after('bio');
            });
        }

        // Status permintaan follow: "accepted" (langsung) atau "pending" (menunggu konfirmasi)
        if (Schema::hasTable('user_follows') && !Schema::hasColumn('user_follows', 'status')) {
            Schema::table('user_follows', function (Blueprint $table) {
                $table->string('status', 16)->default('accepted')->after('following_id');
                $table->index(['following_id', 'status'], 'user_follows_following_status_index');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('user_follows') && Schema::hasColumn('user_follows', 'status')) {
            Schema::table('user_follows', function (Blueprint $table) {
                $table->dropIndex('user_follows_following_status_index');
                $table->dropColumn('status');
            });
        }

        if (Schema::hasTable('users') && Schema::hasColumn('users', 'profile_visibility')) {
            Schema::table('users', function (Blueprint $table) {
                $table->dropColumn('profile_visibility');
            });
        }
    }
};
