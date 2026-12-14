<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    /**
     * Pisahkan OTP registrasi dan OTP reset password.
     */
    public function up(): void
    {
        if (Schema::hasTable('email_otps') && !Schema::hasColumn('email_otps', 'purpose')) {
            Schema::table('email_otps', function (Blueprint $table) {
                $table->string('purpose', 20)->default('register')->after('email');
                $table->index(['email', 'purpose']);
            });
        }
    }

    public function down(): void
    {
        if (Schema::hasTable('email_otps') && Schema::hasColumn('email_otps', 'purpose')) {
            Schema::table('email_otps', function (Blueprint $table) {
                $table->dropIndex(['email', 'purpose']);
                $table->dropColumn('purpose');
            });
        }
    }
};
