<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('bookings', function (Blueprint $table) {
            $table->id();
            $table->string('booking_code')->unique();
            $table->string('user_id');
            $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
            $table->unsignedBigInteger('showtime_id');
            $table->foreign('showtime_id')->references('id')->on('showtimes')->cascadeOnDelete();
            $table->unsignedTinyInteger('total_seats');
            $table->unsignedBigInteger('subtotal');
            $table->unsignedBigInteger('service_fee');
            $table->unsignedBigInteger('total_amount');
            $table->enum('status', ['PENDING', 'PAID', 'EXPIRED', 'CANCELLED', 'FAILED'])->default('PENDING');
            $table->dateTime('expires_at');
            $table->dateTime('paid_at')->nullable();
            $table->timestamps();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('bookings');
    }
};
