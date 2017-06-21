<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_ready_functions.php';

//------------------------------------------------------------------------------
$pozycje = "";

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $pozycje = dajPozycje($zlecenie);
}

if ($pozycje === '') $pozycje = '""';
$data = '{"pozycje":' . $pozycje . "}";
sendHttp($data);

//------------------------------------------------------------------------------
function dajPozycje($zlecenie) {

    $okres = selOrderDeadlines($zlecenie);
    $start = $okres['start'];
    $koniec = $okres['koniec'];

    if ($start == null || $koniec == null) {
        return '';
    }

    $samochod_id = selTruckIdForOrder($zlecenie);
    $pozycje = selOrderPositions($samochod_id, $start, $koniec);

    if (!$pozycje) {
        return '';
    }

    $pozycje = json_encode($pozycje);
//        $pozycje = preg_replace( "/\"(\d+\.*\d*)\"/", '$1', $pozycje );
//        $pozycje = tworzJSON($pozycje);
    $pozycje = str_replace('null', '""', $pozycje);
//        $pozycje = str_replace('c:', 't:', $pozycje);
    return $pozycje;
}
