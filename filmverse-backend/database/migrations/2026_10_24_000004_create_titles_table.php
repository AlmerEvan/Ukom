<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('titles', function (Blueprint $table) {
            $table->string('id')->primary();
            $table->string('title');
            $table->string('poster_url')->nullable();
            $table->string('backdrop_url')->nullable();
            $table->decimal('rating', 3, 1)->default(0.0);
            $table->text('synopsis')->nullable();
            $table->date('release_date')->nullable();
            $table->unsignedInteger('duration')->default(0);
            $table->string('trailer_url')->nullable();
            $table->boolean('is_favorite')->default(false);
            $table->boolean('is_watchlist')->default(false);
            $table->string('type')->default('film'); // film, series, anime, animation
            $table->string('category')->default('FILM'); // FILM, SERIES, ANIMATION
            $table->boolean('is_trending')->default(false);
            $table->unsignedInteger('total_seasons')->nullable();
            $table->unsignedInteger('episode_count')->nullable();
            $table->string('status')->nullable()->default('Ongoing');
            $table->string('studio')->nullable();
            $table->string('director_id')->nullable();
            $table->foreign('director_id')->references('id')->on('people')->nullOnDelete();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('titles');
    }
};
