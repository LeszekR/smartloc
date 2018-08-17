<?php

$nl = '\n';
$slownik;

//------------------------------------------------------------------------------
if (isset($_GET["wiadomosc_id"]) && !empty($_GET["wiadomosc_id"])) {

    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require $ROOT . './src/php/database/database_ready_functions.php';
    require $ROOT . './src/php/utils/dictionary.php';

    $wiadomosc_id = sanitizeText($_GET['wiadomosc_id']);
    $ordSent = selOrderSent($wiadomosc_id);
    $ordSent = prepareOrderSent($ordSent);
}

$data = '{"zlecenie":"' . $ordSent . '"}';

sendHttp($data);

//------------------------------------------------------------------------------
function prepareOrderSent($ordSent) {

    global $nl;
    global $slownik;
    $slownik = dajSlownik(false);

    $ordSent = str_replace('"', "'", $ordSent);
    $ordArr = explode('*', $ordSent);


    
    // general order info
    $nr_zlec_naszego = $ordArr[0];
    $ladunek = $ordArr[1];
    $typ_naczepy = $ordArr[2];
    $nr_referencyjny = $ordArr[3];
    $uwagi_specjalne = $ordArr[4];

    $ordArr = array_slice($ordArr, 5);

    

    // order addresses, ferries, customs
    $loading = orderPlaces($ordArr, 'address');
    $unloading = orderPlaces($ordArr, 'address');

    $ferries = '';
    if (count($ordArr))
        $ferries = orderPlaces($ordArr, 'ferry');
    if ($ferries !== '')
        $ferries = $slownik ['promy_wlk'] . $nl . $ferries . $nl;

    
    $customsBorder = '';
    if (count($ordArr))
        $customsBorder = orderPlaces($ordArr, 'address');
    if ($customsBorder !== '')
        $slownik ['clo_granica_wlk'] . $nl . $customsBorder . $nl;


    $customsFinal = '';
    if (count($ordArr))
        $customsFinal = orderPlaces($ordArr, 'address');
    if ($customsFinal !== '')
        $slownik ['clo_koncowa_wlk'] . $nl . $customsFinal . $nl;

    
    if ($uwagi_specjalne !== '')
        $slownik['uwagi_spec'] . $nl . $uwagi_specjalne;

    
    
    // string formatted for showing in the office comunicator
    $order = $slownik['zlecenie_wlk'] . ': ' . $nr_zlec_naszego . $nl .
            $nl .
            $slownik['typ_naczepy'] . ': ' . $typ_naczepy . $nl .
            $slownik ['ladunek'] . ': ' . $ladunek . $nl .
            $slownik['nr_ref'] . ': ' . $nr_referencyjny . $nl .
            $nl .
            $slownik ['zaladunek_wlk'] . $nl . $loading . $nl .
            $customsBorder .
            $customsFinal .
            $slownik['rozladunek_wlk'] . $nl . $unloading . $nl .
            $ferries .
            $nl .
            $uwagi_specjalne;

    return $order;
}

//------------------------------------------------------------------------------
function orderPlaces(&$ordArr, $type) {

    $nAddr = $ordArr[0];
    $ordArr = array_slice($ordArr, 1);

    $tx = '';

    switch ($type) {

        case 'address' :
            for ($i = 0; $i < $nAddr; $i++)
                $tx .= strOrderPlace($ordArr, $i + 1);
            break;

        case 'ferry' :
            for ($i = 0; $i < $nAddr; $i++)
                $tx .= strOrderFerry($ordArr, $i + 1);

            break;
    }

    return $tx;
}

//------------------------------------------------------------------------------
function strOrderPlace(&$ordArr, $nr) {

    global $slownik;
    global $nl;

    $data_godz_pocz = $ordArr[0];
    $data_godz_konc = $ordArr[1];
    $nazwa_firmy = $ordArr[2];
    $miasto = $ordArr[3];
    $kod = $ordArr[4];
    $kod_2 = $ordArr[5];
    $ulica = $ordArr[6];
    $nr_domu = $ordArr[7];
    $nr_lokalu = $ordArr[8];
    $x = $ordArr[9];
    $y = $ordArr[10];

    $data_godz = '';
    if ($data_godz_pocz !== '') {

        $data_godz = substr($data_godz_pocz, 0, strlen($data_godz_pocz) - 3);

        if ($data_godz_konc !== '') {
            $data_godz_konc = substr($data_godz_konc, 0, strlen($data_godz_konc) - 3);
            $data_godz .= ' - ' . $data_godz_konc;
        }
        $data_godz .= $nl;
    }

    $tx = $nr . ') ' .
            $nazwa_firmy . $nl .
            $data_godz .
            $kod . '-' . $kod_2 . ' ' . $miasto . ', ' .
            $ulica . ' ' . $nr_domu . ', ' . $nr_lokalu . $nl .
            $slownik ['wspolrz_gps'] . ': ' . $x . ' / ' . $y .
            $nl . $nl;
    $ordArr = array_slice($ordArr, 11);
    return $tx;
}

//------------------------------------------------------------------------------
function strOrderFerry(&$ordArr, $nr) {

    global $slownik;
    global $nl;

    $port_wyplyniecia = $ordArr[0];
    $port_docelowy = $ordArr[1];
    $armator = $ordArr[2];
    $data_godz_wyplyn = $ordArr[3];

    $tx = $nr . ') ' .
            $port_wyplyniecia . ' - ' . $port_docelowy .
            ' (' . $armator . ') ' .
            $data_godz_wyplyn .
            $nl;
    $ordArr = array_slice($ordArr, 4);
    return $tx;
}
