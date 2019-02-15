<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_simple_requests.php';

//------------------------------------------------------------------------------
$data = "";

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $kol = "zal_rozl,kolejn,kod,kod_2,miasto,ulica,nr_domu,nr_lokalu";
    $data = sqlSelect('', "public.sl_adres", $kol, "nr_zlec_naszego = $1 ORDER BY kolejn", array($zlecenie));
}
$data = makeJson($data, 'adresy');
$data = str_replace('adunek', '', $data);
sendHttp($data);
