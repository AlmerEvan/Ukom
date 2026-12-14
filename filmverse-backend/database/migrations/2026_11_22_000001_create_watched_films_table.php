<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('watched_films')) {
            Schema::create('watched_films', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('title_id');
                $table->boolean('is_watched')->default(true);
                $table->decimal('rating', 2, 1)->default(0.0);
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->unique(['user_id', 'title_id'], 'watched_films_user_title_unique');
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('watched_films');
    }
};
