<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('seats', function (Blueprint $table) {
            $table->id();
            $table->unsignedBigInteger('studio_id');
            $table->foreign('studio_id')->references('id')->on('studios')->cascadeOnDelete();
            $table->char('row_label', 1);
            $table->unsignedTinyInteger('seat_number');
            $table->enum('seat_type', ['REGULAR', 'SWEETBOX'])->default('REGULAR');
            $table->timestamps();
            $table->unique(['studio_id', 'row_label', 'seat_number']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('seats');
    }
};
