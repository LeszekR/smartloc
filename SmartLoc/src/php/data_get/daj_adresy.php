<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/database/database_simple_requests.php';

//------------------------------------------------------------------------------
$data = "";

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

    $zlecenie = sanitizeText($_GET['zlecenie']);

//    $pelne = false;
//    if (isset($_GET["pelne"]) && !empty($_GET["pelne"])) {
//        $pelne = sanitizeText($_GET["pelne"]);
//    }
//    $data = dajAdresy($zlecenie, $pelne);

    $kol = "zal_rozl,kolejn,kod,kod_2,miasto,ulica,nr_domu,nr_lokalu";
    $data = sqlSelect('', "public.sl_adres", $kol, "nr_zlec_naszego = $1 ORDER BY kolejn", array($zlecenie));
}
$data = makeJson($data, 'adresy');
$data = str_replace('adunek', '', $data);
sendHttp($data);

//------------------------------------------------------------------------------
//function dajAdresy($zlecenie, $pelne) {
//
//    if ($pelne) {
//        $kol = "zal_rozl,kolejn,kod,kod_2,miasto,ulica,nr_domu,nr_lokalu";
//    }
//    else {
//        $kol = "id,zal_rozl,kolejn,zrealizowane AS status,kod,miasto,x,y,"
//                . "klient_start AS t, klient_end AS t_koniec";
//    }
