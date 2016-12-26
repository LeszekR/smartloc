<?php

if (isset($_POST['t']) && !empty($_POST['t'])) {

    $t = htmlspecialchars($_POST['t']);
    $x = htmlspecialchars($_POST['x']);
    $y = htmlspecialchars($_POST['y']);
    $c = htmlspecialchars($_POST['c']);

    zapiszPozycje ($t,$x,$y,$c, true);
}

//------------------------------------------------------------------------------
function zapiszPozycje ($t,$x,$y,$c,$dajIndeks) {
    require '0000_baza_zapytania_proste.php';

    BazaPg::Begin();
    $samochod = sqlSelect("public.sl_kierowca", "samochod_id", "telefon = '$t'");
    
    if ($samochod === null) {
        BazaPg::Rollback();
        exit (1);
    }
    
    $kolumny = "samochod_id, x, y, c";
    $wartosci = "$samochod, $x, $y, $c";
    $i = sqlIndeksInsert("pozycja", $kolumny, $wartosci);
    BazaPg::Commit();
    
    if ($dajIndeks & $i != null)
        return $i;
}
