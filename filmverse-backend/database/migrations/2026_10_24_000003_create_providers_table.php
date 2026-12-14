<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('providers', function (Blueprint $table) {
            $table->id();
            $table->string('key')->unique();
            $table->string('name');
            $table->integer('tmdb_provider_id')->nullable();
            $table->string('type')->default('stream'); // stream, cinema, rent, buy
            $table->boolean('is_cinema')->default(false);
            $table->string('region')->default('Global');
            $table->string('logo_url')->nullable();
            $table->string('search_url_template')->nullable();
            $table->integer('display_priority')->default(1);
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('providers');
    }
};
