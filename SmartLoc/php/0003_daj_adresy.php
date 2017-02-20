<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

    $zlecenie = sanitizeText($_GET['zlecenie']);

    $pelne = false;
    if (isset($_GET["pelne"]) && !empty($_GET["pelne"])) {
        $pelne = sanitizeText($_GET["pelne"]);
    }
    $adresy = dajAdresy($zlecenie, $pelne);
}
$data = '{"adresy":' . $adresy . "}";

sendHttp($data);

//------------------------------------------------------------------------------
function dajAdresy($zlecenie, $pelne) {

    if ($pelne) {
        $kol = "zal_rozl,kolejn,kod,kod_2,miasto,ulica,nr_domu,nr_lokalu";
    }
    else {
        $kol = "zal_rozl,kolejn,kod,miasto,x,y,klient_start AS t, klient_end AS t_koniec";
    }

    $adresy = sqlSelect('',"public.sl_adres", $kol, "nr_zlec_naszego = $1 ORDER BY kolejn", array($zlecenie));
    
    // OBEJSCIE USUNAC!!!!!!!!!!!!!!!!!!!
    /*foreach($adresy as $i=>$foo){
        $adresy[$i]['t'] = ($adresy[$i]['zal_rozl'] == 'rozl' ? "" : "5");
    }*/

    $adresy = json_encode($adresy);
    $adresy = str_replace('null', '""', $adresy);
    $adresy = str_replace('adunek', '', $adresy);

    return $adresy;
}
