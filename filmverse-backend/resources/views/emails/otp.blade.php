<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>FILMVERSE Verification Code</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
            background-color: #0E1117;
            color: #F8F9FA;
            margin: 0;
            padding: 30px;
        }
        .container {
            max-width: 520px;
            margin: 0 auto;
            background-color: #1A1F29;
            border-radius: 12px;
            border: 1px solid #2B3242;
            padding: 36px 30px;
            text-align: center;
        }
        .logo {
            font-size: 28px;
            font-weight: 900;
            letter-spacing: 1px;
            color: #E50914;
            margin-bottom: 24px;
        }
        .logo span {
            color: #F8F9FA;
            font-weight: 300;
        }
        h1 {
            font-size: 22px;
            font-weight: 700;
            margin-bottom: 12px;
            color: #F8F9FA;
        }
        p {
            font-size: 15px;
            line-height: 1.6;
            color: #9CA3AF;
            margin: 0 0 24px;
        }
        .otp-box {
            display: inline-block;
            background-color: #0E1117;
            border: 2px solid #E50914;
            border-radius: 8px;
            padding: 16px 36px;
            font-size: 32px;
            font-weight: 800;
            letter-spacing: 8px;
            color: #FFFFFF;
            margin: 10px 0 24px;
        }
        .footer {
            font-size: 12px;
            color: #6B7280;
            margin-top: 30px;
            border-top: 1px solid #2B3242;
            padding-top: 20px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="logo">FILM<span>VERSE</span></div>
        <h1>Email Verification</h1>
        <p>Hello{{ $name ? ' ' . e($name) : '' }},</p>
        <p>Use the 6-digit verification code below to verify your account. This code expires in <strong>5 minutes</strong>.</p>
        <div class="otp-box">{{ $otp }}</div>
        <p>If you did not request this verification code, please ignore this email.</p>
        <div class="footer">
            &copy; {{ date('Y') }} FILMVERSE. All rights reserved.
        </div>
    </div>
</body>
</html>
