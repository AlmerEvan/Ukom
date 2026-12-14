<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        if (!Schema::hasTable('related_movies')) {
            Schema::create('related_movies', function (Blueprint $table) {
                $table->id();
                $table->string('movie_id');
                $table->string('related_movie_id');
                $table->string('relation_type'); // sequel, prequel, spin_off, same_universe
                $table->timestamps();

                $table->foreign('movie_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->foreign('related_movie_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->unique(['movie_id', 'related_movie_id']);
            });
        }

        if (!Schema::hasTable('similar_movies')) {
            Schema::create('similar_movies', function (Blueprint $table) {
                $table->id();
                $table->string('movie_id');
                $table->string('similar_movie_id');
                $table->decimal('score', 4, 2)->default(1.0);
                $table->timestamps();

                $table->foreign('movie_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->foreign('similar_movie_id')->references('id')->on('titles')->cascadeOnDelete();
                $table->unique(['movie_id', 'similar_movie_id']);
            });
        }
    }

    public function down(): void
    {
        Schema::dropIfExists('similar_movies');
        Schema::dropIfExists('related_movies');
    }
};
