<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('review_likes')) {
            Schema::create('review_likes', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->unsignedBigInteger('review_id');
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('review_id')->references('id')->on('reviews')->cascadeOnDelete();
                $table->unique(['user_id', 'review_id'], 'user_review_likes_unique');
            });
        }

        if (!Schema::hasTable('notifications')) {
            Schema::create('notifications', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('type'); // follow, review_like, ticket_success, remind_added, coming_soon_released, showtime_reminder, account
                $table->string('title');
                $table->text('message');
                $table->string('actor_id')->nullable();
                $table->string('film_id')->nullable();
                $table->unsignedBigInteger('ticket_id')->nullable();
                $table->unsignedBigInteger('review_id')->nullable();
                $table->json('extra_data')->nullable();
                $table->string('action_key')->nullable()->index();
                $table->boolean('is_read')->default(false);
                $table->timestamp('read_at')->nullable();
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->index(['user_id', 'is_read']);
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('review_likes');
        Schema::dropIfExists('notifications');
    }
};
