<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('film_submissions', function (Blueprint $table) {
            $table->bigIncrements('id');
            $table->unsignedBigInteger('cinema_id');
            $table->string('title_id');
            $table->enum('status', ['pending', 'approved', 'rejected'])->default('pending');
            $table->text('rejection_reason')->nullable();
            $table->boolean('removal_requested')->default(false);
            $table->enum('removal_status', ['none', 'pending', 'approved'])->default('none');
            $table->string('reviewed_by')->nullable();
            $table->timestamp('reviewed_at')->nullable();
            $table->timestamps();

            $table->foreign('cinema_id')->references('id')->on('cinemas')->cascadeOnDelete();
            $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
            $table->foreign('reviewed_by')->references('id')->on('users')->nullOnDelete();

            $table->unique(['cinema_id', 'title_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('film_submissions');
    }
};
