<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('studios', function (Blueprint $table) {
            $table->id();
            $table->unsignedBigInteger('cinema_id');
            $table->foreign('cinema_id')->references('id')->on('cinemas')->cascadeOnDelete();
            $table->string('name');
            $table->enum('type', ['REGULAR', 'IMAX', '4DX', 'PREMIERE'])->default('REGULAR');
            $table->unsignedTinyInteger('total_rows');
            $table->unsignedTinyInteger('total_cols');
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('studios');
    }
};
