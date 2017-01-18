<?php

function recordPixHttp($reg_no) {

    $pix_files_addr = '../dane/zdjecia';

    $pix = [];

    foreach ($_FILES as $key => $val) {
        if ($_FILES[$key]['error'] == UPLOAD_ERR_OK) {

            $tmp_name = $_FILES[$key]['tmp_name'];
            $receiv_name = $_FILES[$key]['name'];
            $mime = preg_replace("/.*\./", '', $receiv_name);

            // użyć file API - js podzielić blob na małe - lub zwiększyć limit wielkości pliku akcept. przez php
            // poczytać o cross-site scripting - zabezpieczyć też stosowanie wysokich znaków z unicode, itd.
            $size = $_FILES[$key]['size'];

//            // obsłużyć błąd zbyt dużego pliku
//            if ($rozmiar < 2000000 && preg_match('/[(jpg)(png)(tiff)]/', $mime) === 1) {

                $pic_id = sqlIndeksInsert("nowe_zdjecie_n", 'smartloc.zdjecie', 'nazwa_oryg', '$1', array($receiv_name));
                array_push($pix, $pic_id);

                $pic_id = str_pad($pic_id, 4, '0', STR_PAD_LEFT);
                $pic = $reg_no[0] . '_' . $pic_id . '.' . $mime;

                sqlUpdate('nazwaZdjecia', 'smartloc.zdjecie', 'plik = $1', 'id = $2', array($pic, $pic_id));
                move_uploaded_file($tmp_name, "$pix_files_addr/$pic");
//            }
        }
    }
    
    return $pix;
}
