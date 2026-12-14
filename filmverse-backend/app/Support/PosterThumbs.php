<?php

namespace App\Support;

/**
 * Pembuat thumbnail WebP untuk poster/backdrop yang baru diunggah.
 *
 * - Bersifat opsional: bila ekstensi GD/WebP tidak tersedia, method ini
 *   tidak melakukan apa pun sehingga proses upload tetap berjalan normal.
 * - File asli tidak diubah. Thumbnail disimpan di subfolder `thumbs/`
 *   dengan nama sama (ekstensi .webp), persis seperti hasil
 *   `php tools/gen_thumbs.php`.
 */
class PosterThumbs
{
    /** Ukuran thumbnail per jenis media. */
    private const SIZES = [
        'uploads/posters'   => [300, 450],
        'uploads/backdrops' => [780, 440],
    ];

    /**
     * @param string $relativePath path relatif terhadap disk `public`,
     *                             contoh: `uploads/posters/Poster.jpg`
     */
    public static function make(string $relativePath): void
    {
        try {
            if (!function_exists('imagewebp') || !function_exists('imagecreatefromstring')) {
                return;
            }

            $directory = dirname($relativePath);
            if (!isset(self::SIZES[$directory])) {
                return;
            }

            $sourcePath = storage_path('app/public/' . $relativePath);
            if (!is_file($sourcePath)) {
                return;
            }

            $thumbDir = storage_path('app/public/' . $directory . '/thumbs');
            if (!is_dir($thumbDir) && !mkdir($thumbDir, 0775, true) && !is_dir($thumbDir)) {
                return;
            }

            $contents = @file_get_contents($sourcePath);
            if ($contents === false) {
                return;
            }

            $src = @imagecreatefromstring($contents);
            if (!$src) {
                return;
            }

            [$targetW, $targetH] = self::SIZES[$directory];
            $srcW = imagesx($src);
            $srcH = imagesy($src);

            // Crop tengah mengikuti rasio target
            $targetRatio = $targetW / $targetH;
            $srcRatio = $srcW / max(1, $srcH);
            if ($srcRatio > $targetRatio) {
                $cropW = (int) round($srcH * $targetRatio);
                $cropH = $srcH;
            } else {
                $cropW = $srcW;
                $cropH = (int) round($srcW / $targetRatio);
            }
            $cropX = (int) floor(($srcW - $cropW) / 2);
            $cropY = (int) floor(($srcH - $cropH) / 2);

            $dst = imagecreatetruecolor($targetW, $targetH);
            imagecopyresampled($dst, $src, 0, 0, $cropX, $cropY, $targetW, $targetH, $cropW, $cropH);

            $thumbPath = $thumbDir . '/' . pathinfo($relativePath, PATHINFO_FILENAME) . '.webp';
            @imagewebp($dst, $thumbPath, 80);

            imagedestroy($dst);
            imagedestroy($src);
        } catch (\Throwable $e) {
            // Sengaja diabaikan: thumbnail hanya optimasi, tidak boleh
            // menggagalkan penyimpanan data film.
        }
    }
}
