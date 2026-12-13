<?php
// Historical map response parser. The caller supplies the JSON offline.
class Geocoder {
    public static function getLocation(string $response) {
        $result = json_decode($response, true);
        if (($result['status'] ?? null) !== 'OK') {
            return false;
        }
        return $result['results'][0]['geometry']['location'] ?? false;
    }
}
