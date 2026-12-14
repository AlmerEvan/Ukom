<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('custom_list_comments', function (Blueprint $table) {
            $table->id();
            $table->unsignedBigInteger('list_id');
            $table->string('user_id');
            $table->text('comment');
            $table->timestamps();

            $table->foreign('list_id')->references('id')->on('custom_lists')->cascadeOnDelete();
            $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
            $table->index(['list_id', 'created_at']);
        });

        Schema::create('custom_list_reports', function (Blueprint $table) {
            $table->id();
            $table->unsignedBigInteger('list_id');
            $table->string('reporter_id');
            $table->string('reason', 64)->default('other');
            $table->string('details', 500)->nullable();
            $table->timestamps();

            $table->foreign('list_id')->references('id')->on('custom_lists')->cascadeOnDelete();
            $table->foreign('reporter_id')->references('id')->on('users')->cascadeOnDelete();
            $table->unique(['list_id', 'reporter_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('custom_list_reports');
        Schema::dropIfExists('custom_list_comments');
    }
};
