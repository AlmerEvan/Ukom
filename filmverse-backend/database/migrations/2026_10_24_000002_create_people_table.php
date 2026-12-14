<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('people', function (Blueprint $table) {
            $table->string('id')->primary();
            $table->string('name');
            $table->string('role_type')->default('actor'); // director, actor, etc.
            $table->string('job')->nullable();
            $table->string('department')->nullable();
            $table->string('character_name')->nullable();
            $table->text('short_bio')->nullable();
            $table->integer('birth_year')->nullable();
            $table->string('birth_place')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('people');
    }
};
