<?php

require __DIR__ . '/../get_data/daj_zdjecie.php';

function recordPixHttp($transportId) {

    global $maxPicSize;

    $maxPicSize = getGlobalVar('max_wielk_zdjecia');
    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    
    $pixDir = getGlobalVar('folder_zdjec');

    $pix = [];

    foreach ($_FILES as $key => $val) {
        if ($_FILES[$key]['error'] == UPLOAD_ERR_OK) {

            $tmp_name = $_FILES[$key]['tmp_name'];
            $receiv_name = $_FILES[$key]['name'];
            $mime = preg_replace("/.*\./", '', $receiv_name);

            // ==> poczytać o cross-site scripting - zabezpieczyć też stosowanie wysokich znaków z unicode, itd.

            // zapisanie nazw zdjęcia - oryginalnej i nowej, nadanej przez system
            $picId = insIdPic($receiv_name);
            array_push($pix, $picId);

            $picId = str_pad($picId, 5, '0', STR_PAD_LEFT);
            $picName = $transportId . '_' . $picId . '.' . $mime;

            updPicName($picName, $picId);

            // if picture too big - downsize it
            $size = $_FILES[$key]['size'];
            if ($size > $maxPicSize && preg_match('/[(jpg)(jpeg)(gif)(png)(bmp)]/', $mime) === 1) {
                $_FILES[$key]['tmp_name'] = downsizePic($_FILES[$key]['tmp_name'], null, null, $size);
            }

            // save the file
            move_uploaded_file($tmp_name, __DIR__ . '/../../' . $pixDir . '/' . $picName);
        }
    }

    return $pix;
}
