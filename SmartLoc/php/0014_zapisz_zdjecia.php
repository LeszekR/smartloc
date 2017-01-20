<?php

function recordPixHttp($transportId) {

    $pixFilesAddr = '../dane/zdjecia';

    $pix = [];

    foreach ($_FILES as $key => $val) {
        if ($_FILES[$key]['error'] == UPLOAD_ERR_OK) {

            $tmp_name = $_FILES[$key]['tmp_name'];
            $receiv_name = $_FILES[$key]['name'];
            $mime = preg_replace("/.*\./", '', $receiv_name);

            // ==> poczytać o cross-site scripting - zabezpieczyć też stosowanie wysokich znaków z unicode, itd.
            $size = $_FILES[$key]['size'];

//            // obsłużyć błąd zbyt dużego pliku
//            if ($rozmiar < 2000000 && preg_match('/[(jpg)(png)(tiff)]/', $mime) === 1) {

                $picId = sqlIndeksInsert('newPicture', 'smartloc.zdjecie', 'nazwa_oryg', '$1', array($receiv_name));
                array_push($pix, $picId);

                $picId = str_pad($picId, 4, '0', STR_PAD_LEFT);
                $pic = $transportId[0] . '_' . $picId . '.' . $mime;

                sqlUpdate('nazwaZdjecia', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($pic, $picId));
                move_uploaded_file($tmp_name, "$pixFilesAddr/$pic");
//            }
        }
    }
    
    return $pix;
}
