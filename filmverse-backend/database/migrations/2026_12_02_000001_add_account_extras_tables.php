<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Fitur baru app:
     * - preferensi notifikasi per kategori
     * - custom lists (daftar film buatan user)
     * - laporan review (report review)
     * - permintaan refund tiket
     */
    public function up(): void
    {
        if (!Schema::hasTable('notification_preferences')) {
            Schema::create('notification_preferences', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('category', 32);
                $table->boolean('enabled')->default(true);
                $table->timestamps();

                $table->unique(['user_id', 'category']);
                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
            });
        }

        if (!Schema::hasTable('custom_lists')) {
            Schema::create('custom_lists', function (Blueprint $table) {
                $table->id();
                $table->string('user_id');
                $table->string('name', 120);
                $table->text('description')->nullable();
                $table->boolean('is_public')->default(false);
                $table->timestamps();

                $table->foreign('user_id')->references('id')->on('users')->cascadeOnDelete();
                $table->index(['user_id', 'created_at']);
            });
        }

        if (!Schema::hasTable('custom_list_items')) {
            Schema::create('custom_list_items', function (Blueprint $table) {
                $table->id();
                $table->unsignedBigInteger('list_id');
                $table->string('title_id');
                $table->timestamps();

                $table->unique(['list_id', 'title_id']);
                $table->foreign('list_id')->references('id')->on('custom_lists')->cascadeOnDelete();
                $table->foreign('title_id')->references('id')->on('titles')->cascadeOnDelete();
            });
        }

        if (!Schema::hasTable('review_reports')) {
            Schema::create('review_reports', function (Blueprint $table) {
                $table->id();
                $table->unsignedBigInteger('review_id');
                $table->string('reporter_id');
                $table->string('reason', 64)->default('other');
                $table->text('details')->nullable();
                $table->timestamps();

                $table->unique(['review_id', 'reporter_id']);
                $table->foreign('review_id')->references('id')->on('reviews')->cascadeOnDelete();
                $table->foreign('reporter_id')->references('id')->on('users')->cascadeOnDelete();
            });
        }

        if (Schema::hasTable('bookings') && !Schema::hasColumn('bookings', 'refund_status')) {
            Schema::table('bookings', function (Blueprint $table) {
                $table->string('refund_status', 20)->default('none')->after('status');
                $table->text('refund_reason')->nullable()->after('refund_status');
                $table->timestamp('refund_requested_at')->nullable()->after('refund_reason');
                $table->timestamp('refund_processed_at')->nullable()->after('refund_requested_at');
                $table->index('refund_status');
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('bookings') && Schema::hasColumn('bookings', 'refund_status')) {
            Schema::table('bookings', function (Blueprint $table) {
                $table->dropIndex(['refund_status']);
                $table->dropColumn(['refund_status', 'refund_reason', 'refund_requested_at', 'refund_processed_at']);
            });
        }

        Schema::dropIfExists('review_reports');
        Schema::dropIfExists('custom_list_items');
        Schema::dropIfExists('custom_lists');
        Schema::dropIfExists('notification_preferences');
    }
};
