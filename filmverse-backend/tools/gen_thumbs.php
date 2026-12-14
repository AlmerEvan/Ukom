<?php
/**
 * Generator thumbnail poster/backdrop (WebP).
 *
 * - Poster : 300x450 (rasio 2:3, crop tengah)  -> assets/posters/thumbs
 * - Backdrop: 780x440 (crop tengah)            -> assets/backdrops/thumbs
 *
 * File asli TIDAK diubah/dihapus. Skrip hanya menambah file baru dan
 * melewati file yang thumbnail-nya sudah ada (kecuali --force).
 *
 * Pemakaian:
 *   php tools/gen_thumbs.php            (hanya yang belum punya thumb)
 *   php tools/gen_thumbs.php --force    (timpa semua)
 */

$force = in_array('--force', $argv ?? [], true);

$base = dirname(__DIR__) . DIRECTORY_SEPARATOR . 'storage' . DIRECTORY_SEPARATOR . 'app' . DIRECTORY_SEPARATOR . 'public' . DIRECTORY_SEPARATOR . 'uploads';

$targets = [
    ['dir' => $base . DIRECTORY_SEPARATOR . 'posters', 'thumb' => 'thumbs', 'w' => 300, 'h' => 450],
    ['dir' => $base . DIRECTORY_SEPARATOR . 'backdrops', 'thumb' => 'thumbs', 'w' => 780, 'h' => 440],
];

$exts = ['jpg', 'jpeg', 'png', 'webp'];

$totalIn = 0;
$totalOut = 0;
$made = 0;
$skipped = 0;
$failed = 0;

foreach ($targets as $t) {
    if (!is_dir($t['dir'])) {
        echo "skip (tidak ada): {$t['dir']}\n";
        continue;
    }

    $thumbDir = $t['dir'] . DIRECTORY_SEPARATOR . $t['thumb'];
    if (!is_dir($thumbDir) && !mkdir($thumbDir, 0775, true)) {
        echo "gagal membuat folder: {$thumbDir}\n";
        continue;
    }

    $files = scandir($t['dir']);
    foreach ($files as $file) {
        if ($file === '.' || $file === '..' || $file === $t['thumb']) {
            continue;
        }
        $path = $t['dir'] . DIRECTORY_SEPARATOR . $file;
        if (!is_file($path)) {
            continue;
        }
        $ext = strtolower(pathinfo($file, PATHINFO_EXTENSION));
        if (!in_array($ext, $exts, true)) {
            continue;
        }

        $out = $thumbDir . DIRECTORY_SEPARATOR . pathinfo($file, PATHINFO_FILENAME) . '.webp';
        if (!$force && is_file($out)) {
            $skipped++;
            continue;
        }

        $info = @getimagesize($path);
        if (!$info) {
            $failed++;
            echo "bukan gambar: $file\n";
            continue;
        }

        $src = null;
        switch ($info[2]) {
            case IMAGETYPE_JPEG:
                $src = @imagecreatefromjpeg($path);
                break;
            case IMAGETYPE_PNG:
                $src = @imagecreatefrompng($path);
                break;
            case IMAGETYPE_WEBP:
                $src = @imagecreatefromwebp($path);
                break;
        }
        if (!$src) {
            $failed++;
            echo "gagal baca: $file\n";
            continue;
        }

        $sw = imagesx($src);
        $sh = imagesy($src);

        // Crop tengah mengikuti rasio target
        $targetRatio = $t['w'] / $t['h'];
        $srcRatio = $sw / $sh;
        if ($srcRatio > $targetRatio) {
            $cropH = $sh;
            $cropW = (int) round($sh * $targetRatio);
        } else {
            $cropW = $sw;
            $cropH = (int) round($sw / $targetRatio);
        }
        $cropX = (int) floor(($sw - $cropW) / 2);
        $cropY = (int) floor(($sh - $cropH) / 2);

        $dst = imagecreatetruecolor($t['w'], $t['h']);
        imagecopyresampled($dst, $src, 0, 0, $cropX, $cropY, $t['w'], $t['h'], $cropW, $cropH);

        $ok = imagewebp($dst, $out, 80);
        if (!$ok) {
            // Fallback JPEG bila WebP tidak didukung
            $out = $thumbDir . DIRECTORY_SEPARATOR . pathinfo($file, PATHINFO_FILENAME) . '.jpg';
            $ok = imagejpeg($dst, $out, 82);
        }

        imagedestroy($dst);
        imagedestroy($src);

        if ($ok) {
            $made++;
            $totalIn += filesize($path);
            $totalOut += filesize($out);
        } else {
            $failed++;
            echo "gagal simpan: $file\n";
        }
    }
}

printf(
    "selesai: %d dibuat, %d dilewati, %d gagal\nasli %.1f MB -> thumb %.1f MB\n",
    $made,
    $skipped,
    $failed,
    $totalIn / 1048576,
    $totalOut / 1048576
);
