<?php

//require '0000_sanitacja.php';
// set the sime max upload size in php.ini !
$maxPicSize = 3000000;


//------------------------------------------------------------------------------
// adres i nazwa skąd pobrane zostanie zdjęcie
$adresGlowny = '../dane/zdjecia/';
$adres;
$nazwa;

//------------------------------------------------------------------------------
// wysłanie zdjęcia do hosta
if (isset($_GET["zdjecie"]) && !empty($_GET["zdjecie"])) {

    $nazwa = sanitizeText($_GET["zdjecie"]);
    $adres = $adresGlowny;

    if (file_exists($adres . $nazwa)) {

        // w przypadku zmniejszenia tutaj zmienia się adres zdjęcia na 'tmp'
        if (isset($_GET["szer"]) && !empty($_GET["szer"])) {
            zmniejszZdjecie($adres . $nazwa);
            $typPliku = 'image/jpeg';
        }
        else {
            $info = getimagesize($adres . $nazwa);
            $typPliku = $info['mime'];
        }

        // wysłanie zdjęcia do hosta
        header('Accept-Ranges:bytes');
        header('Content-Type:image/' . $typPliku);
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

        $tSzer = sanitizeText(($_GET["szer"]));
        $tWys = sanitizeText(($_GET["wys"]));
        downsizePic($adres . $nazwa, $tSzer, $tWys);


//        $info = getimagesize($plik);
//        $zSzer = $info[0];
//        $zWys = $info[1];
//
//        if ($tWys / $tSzer > $zWys / $zSzer) {
//            $tWys = $tSzer * $zWys / $zSzer;
//        } else {
//            $tSzer = $tWys * $zSzer / $zWys;
//        }
//
//        switch ($info['mime']) {
//            case 'image/jpeg':
//                $zdj = imagecreatefromjpeg($plik);
//                break;
//            case 'image/gif':
//                $zdj = imagecreatefromgif($plik);
//                break;
//            case 'image/png':
//                $zdj = imagecreatefrompng($plik);
//                break;
//        }
//
//        // utworzenie zmniejszonego zdjęcia i zapisanie w katalogu tymczasowym
//        $tmp = imagecreatetruecolor($tSzer, $tWys);
//        $ok = imagecopyresized($tmp, $zdj, 0, 0, 0, 0, $tSzer, $tWys, $zSzer, $zWys);
//        imagejpeg($tmp, $adres . $nazwa);
    }
}

//        header('Content-Description: File Transfer');
//        header('Content-Type: application/octet-stream');
//        header('Content-Disposition: attachment; filename="' . basename($file) . '"');
//        header('Expires: 0');
//        header('Cache-Control: must-revalidate');
//        header('Pragma: public');
//------------------------------------------------------------------------------
// Either width and height or size must be passed here
//
function downsizePic($file, $width = null, $height = null, $size = null) {

    global $maxPicSize;
    $oldFile = $file;
    $quality;

    $info = getimagesize($file);
    $pxWidth = $info[0];
    $pxHeight = $info[1];

    // option 1. downsizing to size required by GET client
    if ($size === null) {
        if ($height / $width > $pxHeight / $pxWidth) {
            $height = $width * $pxHeight / $pxWidth;
        }
        else {
            $width = $height * $pxWidth / $pxHeight;
        }
    }

    // option 2. downsizing to max-php-upload file size
    else {
//        $ratio = sqrt(sqrt($maxPicSize / $size));
//        $width = (int) ($ratio * $pxWidth);
//        $height = (int) ($ratio * $pxHeight);

        $ext = preg_replace('/(.*\/)/', '', $info['mime']);
        $file = preg_replace("/(\.tmp)$/", '.' . $ext, $file);
        rename($oldFile, $file);
    }

    // conversion to jpg
    switch ($info['mime']) {
        case 'image/jpeg':
            ini_set('gd.jpeg_ignore_warning', 1);
            $pic = imagecreatefromjpeg($file);
            break;
        case 'image/gif':
            $pic = imagecreatefromgif($file);
            break;
        case 'image/png':
            $pic = imagecreatefrompng($file);
            break;
        case 'image/bmp':
            $pic = imagecreatefrombmp($file);
            break;
    }

    // create smaller file and record it in temporary directory
//    $tmp = imagecreatetruecolor($width, $height);
//    $ok = imagecopyresized($tmp, $pic, 0, 0, 0, 0, $width, $height, $pxWidth, $pxHeight);
////    $ok = imagecopyresampled($tmp, $pic, 0, 0, 0, 0, $width, $height, $pxWidth, $pxHeight);

    // ... long version: this procedure creates timelag of seconds - turn it off if blocks the server too much
    $quality = 95;
    do {
        unlink($file);
        imagejpeg($pic, $file, $quality);
        $quality -= 6;
    }
    while (filesize($file) > $maxPicSize);
    imagedestroy($pic);

    // ... quick version - turn it on for speed - the recorded pictures will be unnecces. small though
//    imagejpeg($pic, $file, 75);

    // restore temp name of the pic
    rename($file, $oldFile);
}
