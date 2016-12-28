<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$adresy = '{"adresy":""}';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = htmlspecialchars($_GET['zlecenie']);
    $adresy = dajAdresy($zlecenie);
}
echo $adresy;

//------------------------------------------------------------------------------
function dajAdresy($zlecenie) {

    $adresy = sqlSelect("public.sl_adres", 
                        "zal_rozl,kolejn,kod,miasto,x,y,klient_start AS t", 
                        "nr_zlec_naszego = $zlecenie");

    $adresy = json_encode($adresy);
    $adresy = str_replace('null', '""', $adresy);
    $adresy = str_replace('adunek', '', $adresy);

    return '{"adresy":' . $adresy . '}';
}
