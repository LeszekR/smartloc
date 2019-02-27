<?php

session_start();

//------------------------------------------------------------------------------
$grupa_id = $_SESSION['grupa_id'];
//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));


// pobranie zestawu danych zależnych od grupy i firmy użytkownika
$data = false;

if ($grupa_id === 1 || $grupa_id === 2 || $grupa_id === 3 || $grupa_id === 4 || $grupa_id === 5 || $grupa_id === 100) {

//    global $ROOT;
    require __DIR__ . '/../database/database_simple_requests.php';

    $warunki = kryteriaZlecZamkn($grupa_id);
    $data = dajZleceniaWybrane($grupa_id, $warunki);
}
else {
    exit(1);
}


// połączenie dat i godzin w pojedyncze pola JSON
if (!$data) {
    $data = '';
}
else if (array_key_exists(0, $data)) {
    for ($i = 0; $i < count($data); $i++) {
        zlaczDateGodz($data[$i], 'zalad_termin', 'klient_zal_data', 'klient_zal_godz');
        zlaczDateGodz($data[$i], 'rozlad_termin', 'klient_rozl_data', 'klient_rozl_godz');
        zlaczDateGodz($data[$i], 'prz_zalad_termin', 'przew_zal_data', 'przew_zal_godz');
        zlaczDateGodz($data[$i], 'prz_rozlad_termin', 'przew_rozl_data', 'przew_rozl_godz');
    }
}

sendHttp(makeJson($data, 'samochody'));

//------------------------------------------------------------------------------
// Pobiera z bazy danych zlecenia i samochody w różnych wersjach
// - wszystkie aktualnie monitorowane samochody
// - tylko monitorowane wcześniej zlecenia zamknięte
// zależnie od warunków zapytania
function dajZleceniaWybrane($grupa_id, $warunki) {


    $firma_id = $_SESSION['firma_id'];
    $sql;
    $kli_przew;
    $gosc = '';

//    // gdy nie ma dodatkowych warunków - pobierane są zlecenia aktualnie otwarte
//    if ($warunki === '') {
//        $warunki = '(status IS NULL OR NOT status = \'r\') AND NOT zrealizowane = true';
//    }
    
    // dla celów dev - ograniczamy do tylko trochę zleceń
    $warunki = $warunki . ' ' . ' AND nr_zlec_naszego > \'1899999\'';
//    $limit = ' LIMIT 10';
    $limit = '';
    
    // dostosowanie zapytania do uprawnień użytkownika (spedytor, klient, przewoźnik)
    switch ($grupa_id) {

        case 3:
            $kli_przew = 'nr_zlec_klienta';
            $gosc = 'AND klient_id = ' . $firma_id;
            break;

        case 4:
            $kli_przew = 'nowa_wiadom';
            $gosc = 'AND przewoznik_id = ' . $firma_id;
            break;

        default:
            $kli_przew = 'klient,przewoznik,nowa_wiadom,nr_zlec_klienta, nowa_wiadom';
    }

    $sql = 'SELECT ' .
            $kli_przew . ',
                nr_zlec_naszego, 
                ost_odpyt,
                kierowca,
                sam_nr_rej,
                nacz_nr_rej,
                spedytorzy,
                tel_aktywny,
                status,
                
                klient_zal_data,
                klient_zal_godz,
                klient_rozl_data,
                klient_rozl_godz,

                przew_zal_data,
                przew_zal_godz,
                przew_rozl_data,
                przew_rozl_godz,
                
                ost_poz_x,
                ost_poz_y,
                czas_dojazdu
            
            FROM public.sl_samochod_zlecenie 
            
            WHERE ' . $warunki . ' ' . $gosc . $limit . ';';
    
    return BazaPg::sqlZapytanie(null, $sql, null, false);
}

//------------------------------------------------------------------------------
function zlaczDateGodz(&$dataRow, $poleWynik, $poleData, $poleGodz) {

    $dataRow[$poleWynik] = $dataRow[$poleData];

    if ($dataRow[$poleGodz] !== null)
        $dataRow[$poleWynik] .= ' ' . substr($dataRow[$poleGodz], 0, 5);

    unset($dataRow[$poleData]);
    unset($dataRow[$poleGodz]);
}

//------------------------------------------------------------------------------
// Tworzy warunki wyboru zleceń zamkniętych na podstawie pól wypełnionych w oknie 'okno_zlec_zamkn',
//  te warunki realizuje zapytanie SELECT do widoku sl_samochod_zlecenie.
function kryteriaZlecZamkn($grupa_id) {

    $kryteria = '';

    // numer konkretnego zlecenia
    if (isset($_GET['nr_nasz']) && !empty($_GET['nr_nasz'])) {
        $kryteria = ' nr_zlec_naszego = ' . sanitizeText($_GET['nr_nasz']);
    }
    else if (isset($_GET['nr_klienta']) && !empty($_GET['nr_klienta'])) {
        $kryteria = ' nr_zlec_klienta = ' . sanitizeText($_GET['nr_klienta']);
    }

    // wiele zleceń
    else {

        // Uwaga: kryterium wyboru zleceń zamkniętych wg okresu przyjmuję jako
        // okres od załadunku do rozładunku.
        if (isset($_GET['od']) && !empty($_GET['od'])) {
            $kryteria = ordersTimePeriod($grupa_id);
        }
        // inne kryteria
        if (isset($_GET['klient']) && !empty($_GET['klient'])) {
            $kryteria .= " AND klient = '" . sanitizeText($_GET['klient']) . "'";
        }
        if (isset($_GET['przewoznik']) && !empty($_GET['przewoznik'])) {
            $kryteria .= " AND przewoznik = '" . sanitizeText($_GET['przewoznik']) . "'";
        }
        if (isset($_GET['samochod']) && !empty($_GET['samochod'])) {
            $kryteria .= " AND sam_nr_rej = '" . sanitizeText($_GET['samochod']) . "'";
        }
        if (isset($_GET['naczepa']) && !empty($_GET['naczepa'])) {
            $kryteria .= " AND nacz_nr_rej = '" . sanitizeText($_GET['naczepa']) . "'";
        }
        if (isset($_GET['kierowca']) && !empty($_GET['kierowca'])) {
            $kryteria .= " AND kierowca = '" . sanitizeText($_GET['kierowca']) . "'";
        }
        if (isset($_GET['spedytor']) && !empty($_GET['spedytor'])) {
            $kryteria .= " AND spedytorzy LIKE '%" . sanitizeText($_GET['spedytor']) . "%'";
        }
    }

    if ($kryteria !== '') {
        $kryteria = ' NOT nr_zlec_naszego IS NULL '
                . " AND ((NOT status IS NULL AND status = 'r') OR zrealizowane = true)"
                . $kryteria;
    }

    // gdy nie ma dodatkowych warunków - pobierane są zlecenia aktualnie otwarte
    // oraz zlecenia zakończone nie dawniej niż $daysAfter od dzisiaj
    else {
        $ini = parse_ini_file(__DIR__ . '/../../conf/smartloc.ini');
        $kryteria = "(status IS NULL OR NOT status = 'r') "
                . "AND (zrealizowane = false ". ordersTimePeriod($grupa_id, $ini['daysAfterUnload']) .")";
    }


    return $kryteria;
}

//------------------------------------------------------------------------------
// Ustawia daty w których muszą się zmieścić załadunek i rozładunek wyszukiwanych z bazy zleceń
// $grupa: grupa,do której należy użytkownik
// $default: true - zlecenia aktualne dzisiaj | false: okres zleceń wybrany przez użytkownika dla zlec zamkniętych
// $daysAfter: dni odejmowane od daty końc. wydłużające okres pobieranych zlec.
//
function ordersTimePeriod($grupa_id, $daysAfterUnload = null) {
    $czyjTermin = ($grupa_id === 4) ? 'klient' : 'przew';
   
    // default period : orders with unloading date not older than today less $daysAfter
    if ($daysAfterUnload !== null) {
        $end = date('Y-m-d', time() - 86400 * $daysAfterUnload);
        return ' OR ' . $czyjTermin . "_rozl_data >= '" . $end . "'::date";
//        *******************************************************************************************
//        TODO po testach zmienić warunek na 'OR' - teraz 'AND' służy tylko do ogranicznenia liczby 
//        pobieranych zleceń w czasie testów.
//        return ' AND ' . $czyjTermin . "_rozl_data >= '" . $end . "'::date";
//        *******************************************************************************************
    }
    // period chosen by the user in 'closed orders' window
    else {
        return ' AND ' .
                $czyjTermin . "_zal_data >= '" . sanitizeText($_GET['od']) . "'::date"
                . " AND " .
                $czyjTermin . "_rozl_data <= '" . sanitizeText($_GET['do']) . "'::date";
    }
}
