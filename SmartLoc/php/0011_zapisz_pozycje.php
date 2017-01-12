<?php

require '0000_baza_zapytania_proste.php';

if (isset($_POST['t']) && !empty($_POST['t'])) {

    $t = htmlspecialchars($_POST['t']);
    $x = htmlspecialchars($_POST['x']);
    $y = htmlspecialchars($_POST['y']);
    $c = htmlspecialchars($_POST['c']);

    zapiszPozycje($t, $x, $y, $c);
}

//------------------------------------------------------------------------------
function zapiszPozycje($t, $x, $y, $c) {

    BazaPg::Begin();

    $samochod_id = sqlSelect("public.sl_kierowca", "samochod_id", "telefon = $1", array($t));

    if ($samochod_id === null)
        zapiszBlad(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla telefonu: $t");

    $kolumny = "samochod_id, x, y, c";
    $wartosci = array($samochod_id, $x, $y, $c);
    $parametry = "$1, $2, $3, $4";
    $i = sqlIndeksInsert('zapiszPozycje', "smartloc.pozycja", $kolumny, $parametry, $wartosci);

    BazaPg::Commit();
}
