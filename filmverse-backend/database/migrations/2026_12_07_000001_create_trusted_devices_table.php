<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

/**
 * Perangkat yang sudah dipercaya untuk login tanpa OTP.
 * Login dari perangkat baru (atau yang lama tidak dipakai) memerlukan kode OTP.
 */
return new class extends Migration
{
    public function up(): void
    {
        Schema::create('trusted_devices', function (Blueprint $table) {
            $table->id();
            $table->string('user_id');
            $table->string('device_id');           // ID perangkat dari aplikasi
            $table->string('label')->nullable();   // mis. "Xiaomi Redmi Note 12"
            $table->timestamp('last_used_at')->nullable();
            $table->timestamps();

            $table->unique(['user_id', 'device_id']);
            $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('trusted_devices');
    }
};
