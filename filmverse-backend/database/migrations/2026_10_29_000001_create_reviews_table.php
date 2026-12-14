<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('reviews')) {
            Schema::create('reviews', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('content_id');
                $table->decimal('rating', 2, 1); // 0.5 to 5.0
                $table->text('review_text');
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('content_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->unique(['user_id', 'content_id'], 'user_content_review_unique');
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('reviews');
    }
};
