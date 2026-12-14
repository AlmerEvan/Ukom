<?php

namespace App\Support;

/**
 * Helper untuk menormalkan URL media (poster, backdrop, foto, avatar)
 * agar selalu mengarah ke host yang sedang dipakai (web admin maupun API).
 *
 * Database lama menyimpan URL absolut dengan host tertentu
 * (mis. http://10.0.2.2:8000/storage/... atau http://127.0.0.1:8000/storage/...).
 * URL seperti itu tidak bisa dibuka dari browser web admin, sehingga
 * host-nya diganti dengan host request saat ini. URL eksternal
 * (mis. https://image.tmdb.org/...) dibiarkan apa adanya.
 */
class MediaUrl
{
    public static function normalize(?string $url): ?string
    {
        if ($url === null) {
            return null;
        }

        $url = trim($url);
        if ($url === '') {
            return null;
        }

        // Base URL mengikuti request saat ini (atau APP_URL saat di CLI).
        $base = rtrim(url('/'), '/');

        // Path relatif, mis. /storage/uploads/posters/a.jpg
        if (str_starts_with($url, '/')) {
            return $base . $url;
        }

        // Path relatif tanpa slash depan, mis. storage/uploads/posters/a.jpg
        if (!preg_match('#^(https?:)?//#i', $url)) {
            return $base . '/' . ltrim($url, '/');
        }

        $parts = parse_url($url);
        if ($parts === false || empty($parts['host'])) {
            return $url;
        }

        $host = strtolower($parts['host']);
        $path = $parts['path'] ?? '';
        $query = isset($parts['query']) ? '?' . $parts['query'] : '';

        // Host lokal yang sering tersimpan di database (emulator/loopback/app url).
        $localHosts = ['10.0.2.2', '127.0.0.1', 'localhost', '0.0.0.0'];
        $appHost = strtolower((string) parse_url((string) config('app.url'), PHP_URL_HOST));
        if ($appHost !== '') {
            $localHosts[] = $appHost;
        }

        if (in_array($host, $localHosts, true) || str_starts_with($path, '/storage/')) {
            return $base . $path . $query;
        }

        // URL eksternal (CDN/TMDB) tidak diubah.
        return $url;
    }

    /**
     * Simpan sebagai path relatif agar tidak terikat host tertentu.
     */
    public static function toRelative(?string $url): ?string
    {
        if ($url === null) {
            return null;
        }

        $url = trim($url);
        if ($url === '') {
            return null;
        }

        if (preg_match('#^https?://#i', $url)) {
            $parts = parse_url($url);
            if ($parts === false || empty($parts['path'])) {
                return $url;
            }

            $host = strtolower($parts['host']);
            $path = $parts['path'];
            $appHost = strtolower((string) parse_url((string) config('app.url'), PHP_URL_HOST));
            $localHosts = ['10.0.2.2', '127.0.0.1', 'localhost', '0.0.0.0'];
            if ($appHost !== '') {
                $localHosts[] = $appHost;
            }

            if (in_array($host, $localHosts, true) || str_starts_with($path, '/storage/')) {
                return $path;
            }

            return $url;
        }

        return '/' . ltrim($url, '/');
    }
}
