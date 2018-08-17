<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/database/database_ready_functions.php';

//------------------------------------------------------------------------------
$data = '';

if (isset($_GET["zlecenie"]) && !empty($_GET["zlecenie"])) {
    $zlecenie = sanitizeText($_GET['zlecenie']);
    $data = dajTrase($zlecenie);
}

$data = makeJson($data, 'trasa');
$data = str_replace('adunek', '', $data);

sendHttp($data);

//------------------------------------------------------------------------------
function dajTrase($zlecenie) {

    $trasa = [];

    $okres = selOrderDeadlines($zlecenie);
    $start = $okres['start'];
    $koniec = $okres['koniec'];

    if ($start == null || $koniec == null) {
        return '';
    }

    $samochod_id = selTruckIdForOrder($zlecenie);

    $trasa['adresy'] = selOrderAddrs($zlecenie);
    $trasa['pozycje'] = selOrderPositions($samochod_id, $start, $koniec);
    $trasa['wiadomosci'] = selMessages($samochod_id, $start, $koniec);

    return $trasa;
}
