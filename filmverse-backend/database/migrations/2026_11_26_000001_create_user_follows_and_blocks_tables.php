<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('user_follows')) {
            Schema::create('user_follows', function (Blueprint $table) {
                $table->id();
                $table->string('follower_id');
                $table->string('following_id');
                $table->timestamps();

                $table->foreign('follower_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('following_id')->references('id')->on('users')->cascadeOnDelete();
                $table->unique(['follower_id', 'following_id'], 'user_follows_unique');
            });
        }

        if (!Schema::hasTable('user_blocks')) {
            Schema::create('user_blocks', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('blocked_user_id');
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('blocked_user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->unique(['user_id', 'blocked_user_id'], 'user_blocks_unique');
            });
        }

        if (!Schema::hasTable('user_reports')) {
            Schema::create('user_reports', function (Blueprint $table) {
                $table->id();
                $table->string('reporter_id');
                $table->string('reported_id');
                $table->string('reason')->default('other');
                $table->text('details')->nullable();
                $table->timestamps();

                $table->foreign('reporter_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('reported_id')->references('id')->on('users')->cascadeOnDelete();
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('user_reports');
        Schema::dropIfExists('user_blocks');
        Schema::dropIfExists('user_follows');
    }
};
