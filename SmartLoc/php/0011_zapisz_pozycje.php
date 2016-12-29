<?php

if (isset($_POST['t']) && !empty($_POST['t'])) {

    $t = htmlspecialchars($_POST['t']);
    $x = htmlspecialchars($_POST['x']);
    $y = htmlspecialchars($_POST['y']);
    $c = htmlspecialchars($_POST['c']);

    zapiszPozycje ($t,$x,$y,$c);
}

//------------------------------------------------------------------------------
function zapiszPozycje ($t,$x,$y,$c) {
    require '0000_baza_zapytania_proste.php';

    BazaPg::Begin();

    $samochod_id = sqlSelect("public.sl_kierowca", "samochod_id", "telefon = '$t'");
    
    if ($samochod_id === null) 
        zapiszBlad(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla telefonu: $t");
    
    $kolumny = "samochod_id, x, y, c";
    $wartosci = "$samochod_id, $x, $y, $c";
    $i = sqlIndeksInsert("pozycja", $kolumny, $wartosci);

    BazaPg::Commit();
}
