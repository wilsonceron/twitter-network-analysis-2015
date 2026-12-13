<?php
require_once __DIR__ . '/Geocoder.php';
$rows = file(__DIR__ . '/../../examples/locations.jsonl', FILE_IGNORE_NEW_LINES);
?>
<!doctype html>
<html lang="en">
<meta charset="utf-8">
<title>Synthetic locations</title>
<h1>Synthetic locations</h1>
<svg viewBox="0 0 360 180" width="720" role="img" aria-label="Synthetic points on a longitude and latitude grid">
<rect width="360" height="180" fill="#e8f2fa"/>
<path d="M0 90H360 M180 0V180" stroke="#7799aa"/>
<?php foreach ($rows as $row):
    $point = Geocoder::getLocation($row);
    if (!$point) continue;
?>
<circle cx="<?= 180 + (float)$point['lng'] ?>" cy="<?= 90 - (float)$point['lat'] ?>" r="3" fill="#205684"/>
<?php endforeach; ?>
</svg>
</html>
