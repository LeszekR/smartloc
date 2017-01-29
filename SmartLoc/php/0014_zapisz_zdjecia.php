<?php

require '0004_daj_zdjecie.php';

function recordPixHttp($transportId) {

    global $maxPicSize;
    
    $pixFilesAddr = '../dane/zdjecia';

    $pix = [];

    foreach ($_FILES as $key => $val) {
        if ($_FILES[$key]['error'] == UPLOAD_ERR_OK) {

            $tmp_name = $_FILES[$key]['tmp_name'];
            $receiv_name = $_FILES[$key]['name'];
            $mime = preg_replace("/.*\./", '', $receiv_name);

            // ==> poczytać o cross-site scripting - zabezpieczyć też stosowanie wysokich znaków z unicode, itd.

            // zapisanie nazw zdjęcia - oryginalnej i nowej, nadanej przez system
            $picId = sqlIndeksInsert('newPicture', 'smartloc.zdjecie', 'nazwa_oryg', '$1', array($receiv_name));
            array_push($pix, $picId);

            $picId = str_pad($picId, 4, '0', STR_PAD_LEFT);
            $pic = $transportId[0] . '_' . $picId . '.' . $mime;

            sqlUpdate('nazwaZdjecia', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($pic, $picId));

            // if picture too big - downsize it
            $size = $_FILES[$key]['size'];
            if ($size > $maxPicSize && preg_match('/[(jpg)(png)(tiff)]/', $mime) === 1) {
                $_FILES[$key]['tmp_name'] = downsizePic($_FILES[$key]['tmp_name'], null, null, $size);
            }

            // save the file
            move_uploaded_file($tmp_name, $pixFilesAddr . '/' . $pic);
        }
    }

    return $pix;
}
