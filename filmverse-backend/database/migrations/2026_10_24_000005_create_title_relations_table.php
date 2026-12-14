<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        // Many-to-many: Title <-> Genre
        Schema::create('genre_title', function (Blueprint $table) {
            $table->id();
            $table->string('title_id');
            $table->foreignId('genre_id')->constrained()->cascadeOnDelete();
            $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
            $table->unique(['title_id', 'genre_id']);
        });

        // Many-to-many: Title <-> Provider
        Schema::create('provider_title', function (Blueprint $table) {
            $table->id();
            $table->string('title_id');
            $table->foreignId('provider_id')->constrained()->cascadeOnDelete();
            $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
            $table->unique(['title_id', 'provider_id']);
        });

        // Many-to-many: Title <-> Cast/Crew
        Schema::create('cast_title', function (Blueprint $table) {
            $table->id();
            $table->string('title_id');
            $table->string('person_id');
            $table->string('credit_type')->default('cast');
            $table->string('character_name')->nullable();
            $table->integer('order')->default(0);
            $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
            $table->foreign('person_id')->references('id')->on('people')->cascadeOnDelete();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('cast_title');
        Schema::dropIfExists('provider_title');
        Schema::dropIfExists('genre_title');
    }
};
