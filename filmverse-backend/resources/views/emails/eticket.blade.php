<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <title>E-Ticket FilmVerse</title>
    <style>
        body {
            font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, Helvetica, Arial, sans-serif;
            background-color: #0A0E17;
            color: #F8F9FA;
            margin: 0;
            padding: 24px;
        }
        .container {
            max-width: 560px;
            margin: 0 auto;
            background-color: #1A1F2E;
            border-radius: 12px;
            border: 1px solid #2A3142;
            padding: 32px 28px;
        }
        .header {
            text-align: center;
            border-bottom: 1px solid #2A3142;
            padding-bottom: 20px;
            margin-bottom: 24px;
        }
        .logo {
            font-size: 26px;
            font-weight: 900;
            letter-spacing: 1.5px;
            color: #E50914;
        }
        .logo span {
            color: #F8F9FA;
            font-weight: 300;
        }
        .badge {
            display: inline-block;
            margin-top: 8px;
            padding: 4px 12px;
            background-color: #14381E;
            color: #4CAF50;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 1px;
            border-radius: 4px;
        }
        .ticket-box {
            text-align: center;
            background-color: #0A0E17;
            border: 2px dashed #E50914;
            border-radius: 8px;
            padding: 20px;
            margin-bottom: 24px;
        }
        .ticket-box-label {
            font-size: 12px;
            color: #9CA3AF;
            letter-spacing: 2px;
            text-transform: uppercase;
            margin-bottom: 6px;
        }
        .ticket-code {
            font-family: 'Courier New', Courier, monospace;
            font-size: 24px;
            font-weight: 800;
            letter-spacing: 3px;
            color: #FFFFFF;
        }
        .film-title {
            font-size: 20px;
            font-weight: 700;
            color: #FFFFFF;
            margin: 0 0 16px;
            text-align: center;
        }
        .details-table {
            width: 100%;
            border-collapse: collapse;
            margin-bottom: 24px;
        }
        .details-table td {
            padding: 10px 4px;
            border-bottom: 1px solid rgba(42, 49, 66, 0.6);
            font-size: 14px;
        }
        .details-label {
            color: #9CA3AF;
            width: 35%;
        }
        .details-value {
            color: #F8F9FA;
            font-weight: 600;
            text-align: right;
        }
        .note {
            background-color: #0A0E17;
            border-radius: 6px;
            padding: 12px 16px;
            font-size: 13px;
            color: #9CA3AF;
            line-height: 1.5;
            text-align: center;
            margin-bottom: 20px;
        }
        .footer {
            font-size: 12px;
            color: #6B7280;
            text-align: center;
            border-top: 1px solid #2A3142;
            padding-top: 18px;
        }
    </style>
</head>
<body>
    <div class="container">
        <div class="header">
            <div class="logo">FILM<span>VERSE</span></div>
            <div class="badge">PEMBAYARAN BERHASIL &bull; E-TICKET</div>
        </div>

        <div class="ticket-box">
            <div class="ticket-box-label">Kode Tiket</div>
            <div class="ticket-code">{{ $booking->ticket?->ticket_code ?? $booking->booking_code }}</div>
        </div>

        <div class="film-title">{{ $booking->showtime?->title?->title ?? 'Tiket Bioskop' }}</div>

        <table class="details-table">
            <tr>
                <td class="details-label">Kode Pesanan</td>
                <td class="details-value">{{ $booking->booking_code }}</td>
            </tr>
            <tr>
                <td class="details-label">Bioskop</td>
                <td class="details-value">{{ $booking->showtime?->studio?->cinema?->name ?? 'Bioskop' }}</td>
            </tr>
            <tr>
                <td class="details-label">Studio</td>
                <td class="details-value">{{ $booking->showtime?->studio?->name ?? 'Studio' }}</td>
            </tr>
            <tr>
                <td class="details-label">Jadwal Tayang</td>
                <td class="details-value">
                    {{ $booking->showtime?->start_time ? \Carbon\Carbon::parse($booking->showtime->start_time)->format('d M Y, H:i') . ' WIB' : '-' }}
                </td>
            </tr>
            <tr>
                <td class="details-label">Nomor Kursi</td>
                <td class="details-value">{{ $booking->seat_labels ?? '-' }} ({{ $booking->total_seats ?? 1 }} Kursi)</td>
            </tr>
            <tr>
                <td class="details-label">Nama Penonton</td>
                <td class="details-value">{{ $booking->user?->name ?? 'Penonton' }}</td>
            </tr>
            <tr>
                <td class="details-label">Total Pembayaran</td>
                <td class="details-value" style="color: #E50914;">Rp {{ number_format($booking->total_amount ?? 0, 0, ',', '.') }}</td>
            </tr>
        </table>

        <div class="note">
            Tunjukkan e-ticket ini atau sebutkan <strong>Kode Tiket</strong> kepada petugas bioskop saat memasuki studio. Selamat menonton!
        </div>

        <div class="footer">
            &copy; {{ date('Y') }} FILMVERSE. Pesan ini dikirim secara otomatis, mohon tidak membalas email ini.
        </div>
    </div>
</body>
</html>
