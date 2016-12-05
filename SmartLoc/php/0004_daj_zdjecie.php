<?php

// adres i nazwa skąd pobrane zostanie zdjęcie
$adresGlowny = '../dane/zdjecia/';
$adres;
$nazwa;

//------------------------------------------------------------------------------
// wysłanie zdjęcia do hosta
if (isset($_GET["zdjecie"]) && !empty($_GET["zdjecie"])) {

    $nazwa = htmlspecialchars($_GET["zdjecie"]);
    $adres = $adresGlowny;

    if (file_exists($adres . $nazwa)) {

        if (isset($_GET["szer"]) && !empty($_GET["szer"])) {
            // w przypadku zmniejszenia tutaj zmienia się adres zdjęcia na 'tmp'
            zmniejszZdjecie($adres . $nazwa);
        }
        

        // wysłanie zdjęcia do hosta
//        header('Content-Description: File Transfer');
//        header('Content-Type: application/octet-stream');
//        header('Content-Disposition: attachment; filename="' . basename($file) . '"');
//        header('Expires: 0');
//        header('Cache-Control: must-revalidate');
//        header('Pragma: public');

        header('Accept-Ranges:bytes');
        header('Content-Type:image/jpeg');
        header('Content-Length: ' . filesize($adres . $nazwa));
        readfile($adres . $nazwa);

        exit;
    }
}

//------------------------------------------------------------------------------
function zmniejszZdjecie($plik) {

    global $adresGlowny;
    global $adres;
    global $nazwa;

    // przestawienie adresu na tymczasowy
    $adres = $adresGlowny . 'tmp/';


    // zmniejszenie zdjęcia, jeżeli nie znaleziono gotowej miniatury
    if (!file_exists($adres . $nazwa)) {

        // utworzenie katalogu na tymczasowe małe zdjęcie
        if (!file_exists($adres)) {
            mkdir($adres);
        }

        $tSzer = htmlspecialchars(($_GET["szer"]));
        $tWys = htmlspecialchars(($_GET["wys"]));

        $info = getimagesize($plik);
        $zSzer = $info[0];
        $zWys = $info[1];

        if ($tWys / $tSzer > $zWys / $zSzer) {
            $tWys = $tSzer * $zWys / $zSzer;
        } else {
            $tSzer = $tWys * $zSzer / $zWys;
        }

        switch ($info['mime']) {
            case 'image/jpeg':
                $zdj = imagecreatefromjpeg($plik);
                break;
            case 'image/gif':
                $zdj = imagecreatefromgif($plik);
                break;
            case 'image/png':
                $zdj = imagecreatefrompng($plik);
                break;
        }

// utworzenie zmniejszonego zdjęcia i zapisanie w katalogu tymczasowym
        $tmp = imagecreatetruecolor($tSzer, $tWys);
        $ok = imagecopyresized($tmp, $zdj, 0, 0, 0, 0, $tSzer, $tWys, $zSzer, $zWys);
        imagejpeg($tmp, $adres . $nazwa);
    }
}
