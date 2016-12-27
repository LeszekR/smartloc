<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$pozycje = '{"pozycje":""}';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {

//    $plik = '../dane/json/0003_dane_poz_' . htmlspecialchars($_GET['zlecenie']) . '.json';
//
//    if (file_exists($plik))
//        $pozycje = file_get_contents($plik);

    $zlecenie = htmlspecialchars($_GET['zlecenie']);
    $pozycje = dajPozycje($zlecenie);
}

echo $pozycje;

//------------------------------------------------------------------------------
function dajPozycje($zlecenie) {

    $samochod = sqlSelect("public.sl_zlecenie", "samochod_id", "nr_zlec_naszego = $zlecenie");

    $pozycje = sqlSelect("pozycja", 'id,c,x,y', "samochod_id = $samochod");
    $pozycje = json_encode($pozycje);
    $pozycje = str_replace('null', '""', $pozycje);
    $pozycje = str_replace('c:', 't:', $pozycje);
    return '{"pozycje":' . $pozycje . '}';
}
