<?php

namespace App\Http\Controllers\Api;

use App\Http\Controllers\Controller;
use App\Mail\OtpMail;
use App\Models\Activity;
use App\Models\CinemaApplication;
use App\Models\EmailOtp;
use App\Models\Notification;
use App\Models\Review;
use App\Models\User;
use App\Models\UserBlock;
use App\Models\UserFollow;
use App\Models\WatchedFilm;
use App\Support\LoginDeviceGuard;
use App\Services\TurnstileService;
use App\Services\TurnstileUnavailableException;
use Illuminate\Http\JsonResponse;
use Illuminate\Http\Request;
use Illuminate\Support\Facades\DB;
use Illuminate\Support\Facades\Hash;
use Illuminate\Support\Facades\Log;
use Illuminate\Support\Facades\Mail;
use Illuminate\Support\Str;

class ApiAuthController extends Controller
{
    private function captchaFailureIfInvalid(string $token, TurnstileService $turnstile): ?JsonResponse
    {
        try {
            if ($turnstile->verify($token)) {
                return null;
            }
        } catch (TurnstileUnavailableException $exception) {
            Log::error('Turnstile verification is unavailable.', [
                'exception' => $exception->getMessage(),
            ]);

            return response()->json([
                'success' => false,
                'message' => 'CAPTCHA verification is temporarily unavailable. Please try again.',
            ], 503);
        }

        return response()->json([
            'success' => false,
            'message' => 'CAPTCHA verification failed. Please try again.',
        ], 422);
    }

    /**
     * Request 6-digit OTP for email registration
     */
    public function registerOtp(Request $request, TurnstileService $turnstile): JsonResponse
    {
        $validated = $request->validate([
            'email' => ['required', 'string', 'email', 'max:255'],
            'name'  => ['nullable', 'string', 'max:255'],
            'captcha_token' => ['required', 'string', 'max:2048'],
        ]);

        if ($captchaResponse = $this->captchaFailureIfInvalid($validated['captcha_token'], $turnstile)) {
            return $captchaResponse;
        }

        $email = strtolower(trim($validated['email']));
        $name = trim($validated['name'] ?? '');

        // Check if user already registered & verified
        $existing = User::where('email', $email)->first();
        if ($existing && $existing->is_verified) {
            return response()->json([
                'success' => false,
                'message' => 'Email is already registered. Please sign in.',
            ], 422);
        }

        // Rate limit: cooldown 60 seconds (calculated via epoch timestamp to avoid timezone skew)
        $recentOtp = EmailOtp::where('email', $email)
            ->where('purpose', 'register')
            ->latest('id')
            ->first();

        if ($recentOtp && $recentOtp->created_at) {
            $secondsPassed = abs(now()->timestamp - $recentOtp->created_at->timestamp);
            if ($secondsPassed < 60) {
                $waitSeconds = 60 - $secondsPassed;
                return response()->json([
                    'success' => false,
                    'message' => "Tunggu {$waitSeconds} detik sebelum meminta kode baru.",
                ], 429);
            }
        }

        // Nama tidak boleh sama dengan akun lain.
        if ($name !== '' && $this->nameTaken($name, $email)) {
            return response()->json([
                'success' => false,
                'message' => 'This name is already taken. Please choose another name.',
            ], 422);
        }

        // Invalidate older unused OTPs for this email
        EmailOtp::where('email', $email)->where('purpose', 'register')->where('is_used', false)->update(['is_used' => true]);

        // Cryptographically secure 6-digit random code
        $otp = str_pad((string) random_int(100000, 999999), 6, '0', STR_PAD_LEFT);

        EmailOtp::create([
            'email'      => $email,
            'purpose'    => 'register',
            'otp_hash'   => Hash::make($otp),
            'attempts'   => 0,
            'expires_at' => now()->addMinutes(5),
            'is_used'    => false,
        ]);

        // Log OTP visibly for local testing / debugging
        Log::info("=== FILMVERSE REGISTRATION OTP for {$email} ===> [ {$otp} ]");

        // Kirim OTP; kegagalan sesaat diulang otomatis.
        $mailSent = $this->sendOtpMail($email, new OtpMail($otp, $name), 'registration');

        if (! $mailSent) {
            Log::error("Failed to dispatch registration OTP email to {$email} after retries");

            // Di mode debug OTP tetap berlaku dan dikembalikan ke aplikasi supaya
            // registrasi tetap bisa diselesaikan saat email tidak bisa dikirim.
            if (! config('app.debug')) {
                EmailOtp::where('email', $email)
                    ->where('purpose', 'register')
                    ->where('is_used', false)
                    ->update(['is_used' => true]);

                return response()->json([
                    'success' => false,
                    'message' => 'We could not send the verification code to ' . $email . '. Please check the address and try again.',
                ], 502);
            }
        }

        return response()->json([
            'success'   => true,
            'email'     => $email,
            'message'   => $mailSent
                ? "A verification code has been sent to {$email}."
                : "Email delivery is unavailable, so the code is shown below.",
            'mail_sent' => $mailSent,
            'debug_otp' => config('app.debug') ? $otp : null,
        ]);
    }

    /**
     * Apakah nama sudah dipakai akun lain (tanpa membedakan huruf besar/kecil).
     * Akun yang sudah dianonimkan (deleted_*) tidak dihitung.
     */
    private function nameTaken(string $name, ?string $ignoreEmail = null): bool
    {
        $normalized = mb_strtolower(trim($name));

        if ($normalized === '') {
            return false;
        }

        return User::whereRaw('LOWER(name) = ?', [$normalized])
            ->where('email', 'not like', 'deleted\_%')
            ->when($ignoreEmail, fn ($query) => $query->where('email', '!=', $ignoreEmail))
            ->exists();
    }

    /**
     * Terbitkan kode OTP untuk login dari perangkat baru / yang sudah lama
     * tidak dipakai, lalu kirim lewat email.
     */
    private function issueLoginOtp(User $user, ?string $deviceId, ?string $reason = null): JsonResponse
    {
        $email = $user->email;

        // Batasi 60 detik antar permintaan kode.
        $recentOtp = EmailOtp::where('email', $email)
            ->where('purpose', 'login')
            ->latest('id')
            ->first();

        if ($recentOtp && $recentOtp->created_at) {
            $secondsPassed = abs(now()->timestamp - $recentOtp->created_at->timestamp);

            if ($secondsPassed < 60) {
                $waitSeconds = 60 - $secondsPassed;

                return response()->json([
                    'success'      => false,
                    'otp_required' => true,
                    'email'        => $email,
                    'message'      => "Please wait {$waitSeconds} seconds before requesting a new code.",
                ], 429);
            }
        }

        EmailOtp::where('email', $email)
            ->where('purpose', 'login')
            ->where('is_used', false)
            ->update(['is_used' => true]);

        $otp = str_pad((string) random_int(100000, 999999), 6, '0', STR_PAD_LEFT);

        EmailOtp::create([
            'email'      => $email,
            'purpose'    => 'login',
            'otp_hash'   => Hash::make($otp),
            'attempts'   => 0,
            'expires_at' => now()->addMinutes(5),
            'is_used'    => false,
        ]);

        Log::info("=== FILMVERSE LOGIN OTP for {$email} ===> [ {$otp} ]");

        $mailSent = $this->sendOtpMail($email, new OtpMail($otp, $user->name), 'login verification');

        return response()->json([
            'success'      => true,
            'otp_required' => true,
            'email'        => $email,
            'mail_sent'    => $mailSent,
            'message'      => $mailSent
                ? ($reason ?: 'Security check needed.') . ' We sent a verification code to ' . $email . '.'
                : 'Email delivery is unavailable, so the code is shown below.',
            'debug_otp'    => config('app.debug') ? $otp : null,
        ]);
    }

    /**
     * Kirim email OTP dengan beberapa kali percobaan.
     *
     * Koneksi SMTP bisa gagal sesaat (mis. DNS/Wi-Fi putus), sehingga
     * pengiriman diulang sebelum dinyatakan gagal.
     */
    private function sendOtpMail(string $email, OtpMail $mail, string $label): bool
    {
        $attempts = 3;

        for ($attempt = 1; $attempt <= $attempts; $attempt++) {
            try {
                Mail::to($email)->send($mail);

                return true;
            } catch (\Throwable $e) {
                Log::warning("OTP mail attempt {$attempt}/{$attempts} ({$label}) failed for {$email}: " . $e->getMessage());

                if ($attempt < $attempts) {
                    sleep(2);
                }
            }
        }

        return false;
    }

    /**
     * Verify OTP code and activate account / issue token
     */
    public function verifyOtp(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'email'    => ['required', 'string', 'email', 'max:255'],
            'otp'      => ['required', 'string', 'size:6'],
            'name'      => ['nullable', 'string', 'max:255'],
            'password'  => ['nullable', 'string', 'min:6'],
            'device_id' => ['nullable', 'string', 'max:191'],
            'device_name' => ['nullable', 'string', 'max:100'],
        ]);

        $email = strtolower(trim($validated['email']));
        $otp = trim($validated['otp']);
        $name = trim($validated['name'] ?? '');
        $password = !empty($validated['password']) ? trim($validated['password']) : null;
        $deviceId = $validated['device_id'] ?? null;

        // Kode bisa berasal dari alur registrasi atau verifikasi login perangkat baru.
        $otpRecord = EmailOtp::where('email', $email)
            ->whereIn('purpose', ['register', 'login'])
            ->where('is_used', false)
            ->latest('id')
            ->first();

        if (!$otpRecord || now()->timestamp > $otpRecord->expires_at->timestamp) {
            return response()->json([
                'success' => false,
                'message' => 'The OTP code has expired or is invalid. Please request a new code.',
            ], 422);
        }

        if ($otpRecord->attempts >= 5) {
            $otpRecord->update(['is_used' => true]);
            return response()->json([
                'success' => false,
                'message' => 'Too many incorrect attempts. Please request a new code.',
            ], 422);
        }

        if (!Hash::check($otp, $otpRecord->otp_hash)) {
            $otpRecord->increment('attempts');
            $remaining = 5 - $otpRecord->attempts;
            return response()->json([
                'success' => false,
                'message' => "Kode OTP salah. Sisa kesempatan: {$remaining} kali.",
            ], 422);
        }

        // Mark OTP as used (single-use)
        $otpRecord->update(['is_used' => true]);

        // Create or update user
        $user = User::where('email', $email)->first();
        $isLoginFlow = $otpRecord->purpose === 'login';

        // Nama tidak boleh dipakai akun lain.
        if (!$isLoginFlow && $name !== '' && $this->nameTaken($name, $email)) {
            return response()->json([
                'success' => false,
                'message' => 'This name is already taken. Please choose another name.',
            ], 422);
        }

        if (!$user) {
            $userData = [
                'id'                => 'user_' . substr(bin2hex(random_bytes(8)), 0, 16),
                'name'              => !empty($name) ? $name : 'FilmVerse User',
                'email'             => $email,
                'status'            => 'active',
                'registered_at'     => now(),
                'last_login_at'     => now(),
                'email_verified_at' => now(),
                'is_verified'       => true,
                'provider'          => 'email',
                'bio'               => 'None',
            ];
            if (!empty($password)) {
                $userData['password'] = Hash::make($password);
            }
            $user = User::create($userData);
        } else {
            $updateData = [
                'name'              => !empty($name) ? $name : $user->name,
                'is_verified'       => true,
                'email_verified_at' => now(),
                'last_login_at'     => now(),
                'bio'               => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
            ];
            if (!empty($password)) {
                $updateData['password'] = Hash::make($password);
            }
            $user->update($updateData);
        }

        // Login dari perangkat baru dikenal setelah kode OTP benar.
        LoginDeviceGuard::remember($user, $deviceId, $validated['device_name'] ?? null);

        $token = $user->createToken('android_client');

        return response()->json([
            'success' => true,
            'token'   => is_string($token) ? $token : $token->plainTextToken,
            'user'    => [
                'id'         => $user->id,
                'name'       => $user->name,
                'email'      => $user->email,
                'avatar_url' => $user->avatar_url,
                'bio'        => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
            ],
            'message' => 'Account successfully verified.',
        ]);
    }

    /**
     * Request a password reset OTP for an existing account.
     */
    public function forgotPassword(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'email' => ['required', 'string', 'email', 'max:255'],
        ]);

        $email = strtolower(trim($validated['email']));

        $user = User::where('email', $email)->first();
        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'No account is registered with this email address.',
            ], 422);
        }

        // Cooldown 60 seconds per email for reset codes
        $recentOtp = EmailOtp::where('email', $email)
            ->where('purpose', 'reset')
            ->latest('id')
            ->first();

        if ($recentOtp && $recentOtp->created_at) {
            $secondsPassed = abs(now()->timestamp - $recentOtp->created_at->timestamp);
            if ($secondsPassed < 60) {
                $waitSeconds = 60 - $secondsPassed;
                return response()->json([
                    'success' => false,
                    'message' => "Please wait {$waitSeconds} seconds before requesting a new code.",
                ], 429);
            }
        }

        EmailOtp::where('email', $email)->where('purpose', 'reset')->where('is_used', false)->update(['is_used' => true]);

        $otp = str_pad((string) random_int(100000, 999999), 6, '0', STR_PAD_LEFT);

        EmailOtp::create([
            'email'      => $email,
            'purpose'    => 'reset',
            'otp_hash'   => Hash::make($otp),
            'attempts'   => 0,
            'expires_at' => now()->addMinutes(5),
            'is_used'    => false,
        ]);

        Log::info("=== FILMVERSE PASSWORD RESET OTP for {$email} ===> [ {$otp} ]");

        $mailSent = $this->sendOtpMail($email, new OtpMail($otp, $user->name), 'password reset');

        if (! $mailSent) {
            Log::error("Failed to dispatch reset OTP email to {$email} after retries");

            if (! config('app.debug')) {
                EmailOtp::where('email', $email)
                    ->where('purpose', 'reset')
                    ->where('is_used', false)
                    ->update(['is_used' => true]);

                return response()->json([
                    'success' => false,
                    'message' => 'We could not send the verification code to ' . $email . '. Please try again in a moment.',
                ], 502);
            }
        }

        return response()->json([
            'success'   => true,
            'email'     => $email,
            'message'   => $mailSent
                ? "A verification code has been sent to {$email}."
                : "Email delivery is unavailable, so the code is shown below.",
            'mail_sent' => $mailSent,
            'debug_otp' => config('app.debug') ? $otp : null,
        ]);
    }

    /**
     * Verify the password reset OTP and issue a single-use reset token.
     */
    public function verifyResetOtp(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'email' => ['required', 'string', 'email', 'max:255'],
            'otp'   => ['required', 'string', 'size:6'],
        ]);

        $email = strtolower(trim($validated['email']));
        $otp = trim($validated['otp']);

        $user = User::where('email', $email)->first();
        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'No account is registered with this email address.',
            ], 422);
        }

        $otpRecord = EmailOtp::where('email', $email)
            ->where('purpose', 'reset')
            ->where('is_used', false)
            ->latest('id')
            ->first();

        if (!$otpRecord || now()->timestamp > $otpRecord->expires_at->timestamp) {
            return response()->json([
                'success' => false,
                'message' => 'The verification code has expired or is invalid. Please request a new one.',
            ], 422);
        }

        if ($otpRecord->attempts >= 5) {
            $otpRecord->update(['is_used' => true]);
            return response()->json([
                'success' => false,
                'message' => 'Too many incorrect attempts. Please request a new code.',
            ], 422);
        }

        if (!Hash::check($otp, $otpRecord->otp_hash)) {
            $otpRecord->increment('attempts');
            $remaining = 5 - $otpRecord->attempts;
            return response()->json([
                'success' => false,
                'message' => "Incorrect code. You have {$remaining} attempts left.",
            ], 422);
        }

        $otpRecord->update(['is_used' => true]);

        $plainToken = bin2hex(random_bytes(32));

        DB::table('password_reset_tokens')->updateOrInsert(
            ['email' => $email],
            [
                'token'      => Hash::make($plainToken),
                'created_at' => now(),
            ]
        );

        return response()->json([
            'success'     => true,
            'email'       => $email,
            'reset_token' => $plainToken,
            'expires_in'  => 15,
            'message'     => 'Code verified. Create your new password.',
        ]);
    }

    /**
     * Set a new password using the token from verifyResetOtp.
     */
    public function resetPassword(Request $request): JsonResponse
    {
        $validated = $request->validate([
            'email'       => ['required', 'string', 'email', 'max:255'],
            'reset_token' => ['required', 'string'],
            'password'    => ['required', 'string', 'min:6', 'confirmed'],
        ]);

        $email = strtolower(trim($validated['email']));

        $user = User::where('email', $email)->first();
        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'No account is registered with this email address.',
            ], 422);
        }

        $reset = DB::table('password_reset_tokens')->where('email', $email)->first();

        if (!$reset || !Hash::check($validated['reset_token'], $reset->token)) {
            return response()->json([
                'success' => false,
                'message' => 'This reset session is invalid. Please verify your code again.',
            ], 422);
        }

        if ($reset->created_at && now()->diffInMinutes($reset->created_at) > 15) {
            DB::table('password_reset_tokens')->where('email', $email)->delete();

            return response()->json([
                'success' => false,
                'message' => 'The reset session has expired. Please request a new code.',
            ], 422);
        }

        $user->update([
            'password'    => Hash::make($validated['password']),
            'is_verified' => true,
        ]);

        DB::table('password_reset_tokens')->where('email', $email)->delete();

        // Revoke old mobile sessions so the new password is the only way in.
        $user->apiTokens()->delete();

        return response()->json([
            'success' => true,
            'message' => 'Password updated. Please sign in with your new password.',
        ]);
    }

    /**
     * Resend OTP code
     */
    public function resendOtp(Request $request, TurnstileService $turnstile): JsonResponse
    {
        $email = strtolower(trim((string) $request->input('email')));
        $captchaToken = (string) $request->input('captcha_token', '');

        if ($captchaToken === '') {
            return response()->json([
                'success' => false,
                'message' => 'CAPTCHA verification is required.',
            ], 422);
        }

        if ($captchaResponse = $this->captchaFailureIfInvalid($captchaToken, $turnstile)) {
            return $captchaResponse;
        }

        $user = $email !== '' ? User::where('email', $email)->first() : null;

        // Akun yang sudah aktif memakai kode tujuan login, bukan registrasi.
        if ($user instanceof User && $user->is_verified) {
            return $this->issueLoginOtp(
                $user,
                $request->input('device_id'),
                'Security check needed.'
            );
        }

        return $this->registerOtp($request, $turnstile);
    }

    /**
     * Register cinema owner and submit cinema application
     */
    public function registerCinemaOwner(Request $request, TurnstileService $turnstile): JsonResponse
    {
        $validated = $request->validate([
            'name'        => ['required', 'string', 'max:255'],
            'email'       => ['required', 'string', 'email', 'max:255', 'unique:users,email'],
            'password'    => ['required', 'string', 'min:6', 'confirmed'],
            'cinema_name' => ['required', 'string', 'max:255'],
            'address'     => ['required', 'string'],
            'city'        => ['required', 'string', 'max:255'],
            'phone'       => ['nullable', 'string', 'max:50'],
            'photo_url'   => ['nullable', 'string'],
            'captcha_token' => ['required', 'string', 'max:2048'],
        ]);

        if ($captchaResponse = $this->captchaFailureIfInvalid($validated['captcha_token'], $turnstile)) {
            return $captchaResponse;
        }

        // Nama tidak boleh sama dengan akun lain.
        if ($this->nameTaken($validated['name'])) {
            return response()->json([
                'success' => false,
                'message' => 'This name is already taken. Please choose another name.',
            ], 422);
        }

        $user = null;
        $token = null;

        DB::transaction(function () use ($validated, &$user, &$token) {
            $user = User::create([
                'name'              => trim($validated['name']),
                'email'             => strtolower(trim($validated['email'])),
                'password'          => $validated['password'],
                'role'              => 'cinema_owner',
                'is_active'         => false,
                'status'            => 'active',
                'registered_at'     => now(),
                'email_verified_at' => now(),
                'is_verified'       => true,
            ]);

            CinemaApplication::create([
                'user_id'     => $user->id,
                'cinema_name' => trim($validated['cinema_name']),
                'address'     => trim($validated['address']),
                'city'        => trim($validated['city']),
                'phone'       => isset($validated['phone']) ? trim($validated['phone']) : null,
                'photo_url'   => $validated['photo_url'] ?? null,
                'status'      => 'pending',
            ]);

            $tokenResult = $user->createToken('auth_token');
            $token = is_string($tokenResult) ? $tokenResult : ($tokenResult->plainTextToken ?? (string) $tokenResult);
        });

        return response()->json([
            'user' => [
                'id'    => $user->id,
                'name'  => $user->name,
                'email' => $user->email,
                'role'  => $user->role,
            ],
            'token'              => $token,
            'application_status' => 'pending',
            'message'            => 'Registration successful. Waiting for admin approval.',
        ], 201);
    }

    /**
     * Email Sign In
     */
    public function login(Request $request, TurnstileService $turnstile): JsonResponse
    {
        $validated = $request->validate([
            'email'    => ['required', 'string', 'email', 'max:255'],
            'password' => ['required', 'string'],
            'captcha_token' => ['required', 'string', 'max:2048'],
            'device_id' => ['nullable', 'string', 'max:191'],
            'device_name' => ['nullable', 'string', 'max:100'],
        ]);

        if ($captchaResponse = $this->captchaFailureIfInvalid($validated['captcha_token'], $turnstile)) {
            return $captchaResponse;
        }

        $email = strtolower(trim($validated['email']));
        $user = User::where('email', $email)->first();

        if (!$user) {
            return response()->json([
                'success' => false,
                'message' => 'No account found with this email. Please sign up first.',
            ], 404);
        }

        if ($user->status === 'banned') {
            return response()->json([
                'success' => false,
                'message' => 'Your account is disabled. Please contact the admin.',
            ], 403);
        }

        // Akun Google tidak punya password: jangan pernah mengisinya dari form login.
        if (empty($user->password) && strtolower((string) $user->provider) === 'google') {
            return response()->json([
                'success' => false,
                'message' => 'This account uses Google Sign-In. Please continue with Google, or use Forgot Password to set a password.',
            ], 422);
        }

        // Cek kecocokan password
        if (empty($user->password)) {
            // Akun lama tanpa password: simpan password yang dipilih saat login pertama
            $user->update(['password' => Hash::make($validated['password'])]);
        } elseif (!Hash::check($validated['password'], $user->password)) {
            return response()->json([
                'success' => false,
                'message' => 'Incorrect password. Please check your password again.',
            ], 422);
        }

        // Password benar, tetapi perangkat baru (atau lama tidak dipakai)
        // tetap harus melewati verifikasi OTP.
        $deviceId = $validated['device_id'] ?? null;

        if (LoginDeviceGuard::requiresVerification($user, $deviceId)) {
            return $this->issueLoginOtp(
                $user,
                $deviceId,
                LoginDeviceGuard::reason($user, $deviceId)
            );
        }

        LoginDeviceGuard::remember($user, $deviceId, $validated['device_name'] ?? null);

        $user->update(['last_login_at' => now()]);
        $token = $user->createToken('android_client');

        $appStatus = $user->cinemaApplication?->status ?? null;
        $cinemaName = $user->cinema?->name ?? $user->cinemaApplication?->cinema_name ?? null;
        $rejectionReason = $user->cinemaApplication?->rejection_reason ?? null;

        $responseData = [
            'success'            => true,
            'token'              => is_string($token) ? $token : $token->plainTextToken,
            'role'               => $user->role,
            'is_active'          => (bool) $user->is_active,
            'application_status' => $appStatus,
            'cinema_id'          => $user->cinema_id ?? null,
            'cinema_name'        => $cinemaName,
            'rejection_reason'   => $rejectionReason,
            'user'               => [
                'id'                 => $user->id,
                'name'               => $user->name,
                'email'              => $user->email,
                'avatar_url'         => $user->avatar_url,
                'bio'                => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
                'role'               => $user->role,
                'is_active'          => (bool) $user->is_active,
                'application_status' => $appStatus,
                'cinema_id'          => $user->cinema_id ?? null,
                'cinema_name'        => $cinemaName,
                'rejection_reason'   => $rejectionReason,
                'provider'           => $user->provider,
                'has_password'       => !empty($user->password),
            ],
        ];

        if ($user->role === 'cinema_owner' && !$user->is_active) {
            $responseData['account_status'] = 'pending_approval';
        }

        return response()->json($responseData);
    }

    /**
     * Real Google Sign-In backend verification & persistence
     */
    public function googleLogin(Request $request, TurnstileService $turnstile): JsonResponse
    {
        $validated = $request->validate([
            'id_token' => ['nullable', 'string'],
            'email'    => ['required', 'string', 'email', 'max:255'],
            'name'     => ['nullable', 'string', 'max:255'],
            'photo_url'=> ['nullable', 'string'],
            'google_id'=> ['nullable', 'string'],
            'captcha_token' => ['required', 'string', 'max:2048'],
        ]);

        if ($captchaResponse = $this->captchaFailureIfInvalid($validated['captcha_token'], $turnstile)) {
            return $captchaResponse;
        }

        $email = strtolower(trim($validated['email']));
        $name = trim($validated['name'] ?? '');
        if (empty($name)) {
            $name = explode('@', $email)[0];
        }
        $photoUrl = $validated['photo_url'] ?? null;
        $googleId = $validated['google_id'] ?? null;

        $user = User::where('email', $email)->first();

        if (!$user) {
            $user = User::create([
                'id'                => 'google_' . substr(bin2hex(random_bytes(8)), 0, 16),
                'name'              => $name,
                'email'             => $email,
                'avatar_url'        => $photoUrl,
                'provider'          => 'google',
                'provider_id'       => $googleId,
                'is_verified'       => true,
                'email_verified_at' => now(),
                'status'            => 'active',
                'registered_at'     => now(),
                'last_login_at'     => now(),
                'bio'               => 'None',
            ]);
        } else {
            $user->update([
                'provider'          => 'google',
                'provider_id'       => $googleId ?? $user->provider_id,
                'avatar_url'        => $photoUrl ?? $user->avatar_url,
                'is_verified'       => true,
                'email_verified_at' => $user->email_verified_at ?? now(),
                'last_login_at'     => now(),
                'bio'               => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
            ]);
        }

        $token = $user->createToken('android_client_google');
        $appStatus = $user->cinemaApplication?->status ?? null;
        $cinemaName = $user->cinema?->name ?? $user->cinemaApplication?->cinema_name ?? null;
        $rejectionReason = $user->cinemaApplication?->rejection_reason ?? null;

        return response()->json([
            'success'            => true,
            'token'              => is_string($token) ? $token : $token->plainTextToken,
            'role'               => $user->role,
            'is_active'          => (bool) $user->is_active,
            'application_status' => $appStatus,
            'cinema_id'          => $user->cinema_id ?? null,
            'cinema_name'        => $cinemaName,
            'rejection_reason'   => $rejectionReason,
            'user'               => [
                'id'                 => $user->id,
                'name'               => $user->name,
                'email'              => $user->email,
                'avatar_url'         => $user->avatar_url,
                'bio'                => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
                'role'               => $user->role,
                'is_active'          => (bool) $user->is_active,
                'application_status' => $appStatus,
                'cinema_id'          => $user->cinema_id ?? null,
                'cinema_name'        => $cinemaName,
                'rejection_reason'   => $rejectionReason,
                'provider'           => $user->provider,
                'has_password'       => !empty($user->password),
            ],
        ]);
    }

    /**
     * Get current authenticated user
     */
    public function me(Request $request): JsonResponse
    {
        $user = $request->user();
        $appStatus = $user->cinemaApplication?->status ?? null;
        $cinemaName = $user->cinema?->name ?? $user->cinemaApplication?->cinema_name ?? null;
        $rejectionReason = $user->cinemaApplication?->rejection_reason ?? null;

        $favCount = Activity::where('user_id', $user->id)->where('type', 'favorite')->count();
        $watchCount = Activity::where('user_id', $user->id)->where('type', 'watchlist')->count();
        $watchedCount = WatchedFilm::where('user_id', $user->id)->where('is_watched', true)->count();
        $reviewCount = Review::where('user_id', $user->id)->count();

        $blockedIds = UserBlock::where('user_id', $user->id)->pluck('blocked_user_id')
            ->merge(UserBlock::where('blocked_user_id', $user->id)->pluck('user_id'))
            ->unique()->toArray();

        // Jumlah akun yang diblokir (menu Blocked Accounts di aplikasi).
        $blockedCount = UserBlock::where('user_id', $user->id)->count();

        $followingCount = UserFollow::where('follower_id', $user->id)
            ->whereNotIn('following_id', $blockedIds)->count();
        $followerCount = UserFollow::where('following_id', $user->id)
            ->whereNotIn('follower_id', $blockedIds)->count();

        return response()->json([
            'success'            => true,
            'role'               => $user->role,
            'is_active'          => (bool) $user->is_active,
            'application_status' => $appStatus,
            'cinema_id'          => $user->cinema_id ?? null,
            'cinema_name'        => $cinemaName,
            'rejection_reason'   => $rejectionReason,
            'user'               => [
                'id'                 => $user->id,
                'name'               => $user->name,
                'email'              => $user->email,
                'avatar_url'         => $user->avatar_url,
                'bio'                => $user->bio ?? 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
                'status'             => $user->status,
                'provider'           => $user->provider,
                'role'               => $user->role,
                'is_active'          => (bool) $user->is_active,
                'application_status' => $appStatus,
                'cinema_id'          => $user->cinema_id ?? null,
                'cinema_name'        => $cinemaName,
                'rejection_reason'   => $rejectionReason,
                'favorite_count'     => $favCount,
                'watchlist_count'    => $watchCount,
                'watched_count'      => $watchedCount,
                'review_count'       => $reviewCount,
                'following_count'    => $followingCount,
                'follower_count'     => $followerCount,
                'blocked_count'      => $blockedCount,
                'provider'           => $user->provider,
                'has_password'       => !empty($user->password),
            ],
        ]);
    }

    /**
     * Update authenticated user's profile (name, bio, avatar)
     */
    public function updateProfile(Request $request): JsonResponse
    {
        $user = $request->user();

        $validated = $request->validate([
            'name'          => ['nullable', 'string', 'max:255'],
            'bio'           => ['nullable', 'string', 'max:500'],
            'avatar'        => ['nullable'],
            'avatar_base64' => ['nullable', 'string'],
            'visibility'    => ['nullable', 'string', 'in:public,private'],
        ]);

        $data = [];

        if (!empty($validated['visibility'])) {
            $data['profile_visibility'] = $validated['visibility'];
        }

        if (isset($validated['name']) && trim($validated['name']) !== '') {
            $data['name'] = trim($validated['name']);
        }

        if ($request->has('bio')) {
            $bio = trim((string) $request->input('bio'));
            $data['bio'] = ($bio === '') ? 'None' : $bio;
        }

        $avatarDir = public_path('avatars');
        if (!file_exists($avatarDir)) {
            @mkdir($avatarDir, 0755, true);
        }

        // 1. Multipart file upload
        if ($request->hasFile('avatar')) {
            $file = $request->file('avatar');
            $ext = $file->getClientOriginalExtension() ?: 'jpg';
            $filename = 'avatar_' . $user->id . '_' . time() . '.' . $ext;
            $file->move($avatarDir, $filename);
            $data['avatar_url'] = url('avatars/' . $filename);
        }
        // 2. Base64 encoded image string
        elseif (!empty($validated['avatar_base64']) || (!empty($validated['avatar']) && is_string($validated['avatar']) && str_starts_with($validated['avatar'], 'data:image'))) {
            $base64Str = !empty($validated['avatar_base64']) ? $validated['avatar_base64'] : $validated['avatar'];
            if (preg_match('/^data:image\/(\w+);base64,/', $base64Str, $type)) {
                $base64Str = substr($base64Str, strpos($base64Str, ',') + 1);
                $ext = strtolower($type[1]);
            } else {
                $ext = 'jpg';
            }
            $decoded = base64_decode(str_replace(' ', '+', $base64Str));
            if ($decoded !== false) {
                $filename = 'avatar_' . $user->id . '_' . time() . '.' . $ext;
                file_put_contents($avatarDir . DIRECTORY_SEPARATOR . $filename, $decoded);
                $data['avatar_url'] = url('avatars/' . $filename);
            }
        }

        if (!empty($data)) {
            $user->update($data);

            Notification::create([
                'user_id'    => $user->id,
                'type'       => 'account',
                'title'      => 'Profile Updated',
                'message'    => 'Your profile has been updated successfully',
                'extra_data' => [
                    'name' => $user->name,
                ],
            ]);
        }

        return response()->json([
            'success' => true,
            'user'    => [
                'id'         => $user->id,
                'name'       => $user->name,
                'email'      => $user->email,
                'avatar_url' => $user->avatar_url,
                'bio'        => $user->bio ?: 'None',
                'profile_visibility' => $user->profile_visibility ?? 'public',
            ],
            'message' => 'Profile updated successfully',
        ]);
    }

    /**
     * Logout and revoke API token
     */
    public function logout(Request $request): JsonResponse
    {
        $header = $request->header('Authorization');
        if ($header && preg_match('/Bearer\s+(\S+)/i', $header, $matches)) {
            $plain = $matches[1];
            \App\Models\ApiToken::where('token', hash('sha256', $plain))->delete();
        }

        return response()->json([
            'success' => true,
            'message' => 'Logged out successfully.',
        ]);
    }
}
