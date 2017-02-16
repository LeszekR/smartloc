<?php


//------------------------------------------------------------------------------
$pixDir;
$picPath;
$picName;

//------------------------------------------------------------------------------
if (isset($_GET["zdjecie"]) && !empty($_GET["zdjecie"])) {
    
    require '0000_baza_zapytania_gotowe.php';

    global $pixDir;
    global $picPath;
    global $picName;

    $pixDir = getGlobalVar('folder_zdjec');
    $picPath = $pixDir;
    $picName = sanitizeText($_GET["zdjecie"]);

    if (file_exists($picPath . $picName)) {

        // in case of downsizing the pic's address here is being changed to 'tmp'
        if (isset($_GET["szer"]) && !empty($_GET["szer"])) {
            downsizeNewPic($picPath . $picName);
            $typPliku = 'image/jpeg';
        }
        else {
            $info = getimagesize($picPath . $picName);
            $typPliku = $info['mime'];
        }

        // send the pic to host
        header('Accept-Ranges:bytes');
        header('Content-Type:image/' . $typPliku);
        header('Content-Length: ' . filesize($picPath . $picName));
        readfile($picPath . $picName);

        exit;
    }
}

//------------------------------------------------------------------------------
function downsizeNewPic($plik) {

    global $pixDir;
    global $picPath;
    global $picName;

    // switch the address to 'tmp'
    $picPath = $pixDir . 'tmp/';


    // downsize the pic if no ready miniaturized version of it has been found in tmp dir
    if (!file_exists($picPath . $picName)) {

        // make sure the tmp dir exists
        if (!file_exists($picPath)) {
            mkdir($picPath);
        }

        $tSzer = sanitizeText(($_GET["szer"]));
        $tWys = sanitizeText(($_GET["wys"]));
        downsizePic($picPath . $picName, $tSzer, $tWys);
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
function downsizePic($file, $width = null, $height = null, $size = null) {

    $oldFile = $file;
    $quality;

    $info = getimagesize($file);
    $pxWidth = $info[0];
    $pxHeight = $info[1];

    // option 1. downsize to size required by GET client
    if ($size === null) {
        if ($height / $width > $pxHeight / $pxWidth) {
            $height = $width * $pxHeight / $pxWidth;
        }
        else {
            $width = $height * $pxWidth / $pxHeight;
        }
    }

    // option 2. downsize to max-php-upload file size
    else {
        $maxPicSize = getGlobalVar('max_wielk_zdjecia');
    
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
