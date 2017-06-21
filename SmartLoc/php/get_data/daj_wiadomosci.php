<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_ready_functions.php';

//------------------------------------------------------------------------------
$data = '';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $data = dajWiadomosci($zlecenie);
}

sendHttp(makeJson($data, 'wiadomosci'));

//------------------------------------------------------------------------------
function dajWiadomosci($zlecenie) {

    // czasy początku i końca zlecenia
    $okres = selOrderDeadlines($zlecenie);
    $start = $okres['start'];
    $koniec = $okres['koniec'];

    if ($start == null || $koniec == null) {
        return '';
    }

    $samochod_id = selTruckIdForOrder($zlecenie);

    $wiadomosci = selMessages($samochod_id, $start, $koniec);
    if (!$wiadomosci) {
        return '';
    }
    
    return $wiadomosci;
}
