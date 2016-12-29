<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
//$adresy = '{"adresy":""}';

//if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

$zlecenie = htmlspecialchars($_GET['zlecenie']);

$pelne = false;
if (isset($_GET["pelne"]) &&!empty($_GET["pelne"])) {
    $pelne = htmlspecialchars($_GET["pelne"]);
}
$adresy = dajAdresy($zlecenie, $pelne);
//}

echo $adresy;

//------------------------------------------------------------------------------
function dajAdresy($zlecenie, $pelne) {

    if ($pelne) {
        $sql = "zal_rozl,kolejn,kod,kod_2,miasto,ulica,nr_domu,nr_lokalu";
    } else {
        $sql = "zal_rozl,kolejn,kod,miasto,x,y,klient_start AS t";
    }

    $adresy = sqlSelect("public.sl_adres", $sql, 
                        "nr_zlec_naszego = $zlecenie ORDER BY kolejn");

    $adresy = json_encode($adresy);
    $adresy = str_replace('null', '""', $adresy);
    $adresy = str_replace('adunek', '', $adresy);

    return '{"adresy":' . $adresy . '}';
}
