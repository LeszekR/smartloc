<?php

session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_simple_requests.php';


//------------------------------------------------------------------------------
$grupa_id = $_SESSION['grupa_id'];


// pobranie zestawu danych zależnych od grupy i firmy użytkownika
$data = '';
if ($grupa_id === 1 || $grupa_id === 2 || $grupa_id === 3 || $grupa_id === 4 || $grupa_id === 5) {
    $data = dajZleceniaWybrane($grupa_id);
}
else {
    exit(1);
}


if ($data !== '') {
    for ($i = 0; $i < count($data); $i++) {
        zlaczDateGodz($data, $i, 'zalad_termin', 'klient_zal_data', 'klient_zal_godz');
        zlaczDateGodz($data, $i, 'rozlad_termin', 'klient_rozl_data', 'klient_rozl_godz');
        zlaczDateGodz($data, $i, 'prz_zalad_termin', 'przew_zal_data', 'przew_zal_godz');
        zlaczDateGodz($data, $i, 'prz_rozlad_termin', 'przew_rozl_data', 'przew_rozl_godz');
    }
}

sendHttp(makeJson($data, 'samochody'));

//------------------------------------------------------------------------------
function dajZleceniaWybrane($grupa_id, $warunki = null) {


    $firma_id = $_SESSION['firma_id'];
    $sql;
    $kli_przew;
    $gosc = '';

    // gdy nie ma dodatkowych warunków - pobierane są zlecenia aktualnie otwarte
    if ($warunki === null)
        $warunki =  "(status IS NULL OR NOT status = 'r') AND NOT zrealizowane = true";

    
    // dostosowanie zapytania do uprawnień użytkownika (spedytor, klient, przewoźnik)
    switch ($grupa_id) {

        case 1:
            $kli_przew = 'klient,przewoznik,nowa_wiadom,nr_zlec_klienta, nowa_wiadom';
            break;

        case 2:
            $kli_przew = 'klient,przewoznik,nowa_wiadom,nr_zlec_klienta, nowa_wiadom';
            break;

        case 3:
            $kli_przew = 'nr_zlec_klienta';
            $gosc = 'AND klient_id = ' . $firma_id;
            break;

        case 4:
            $kli_przew = 'nowa_wiadom';
            $gosc = 'AND przewoznik_id = ' . $firma_id;
            break;

        case 5:
            $kli_przew = 'nr_zlec_klienta, nowa_wiadom';
            $gosc = ' AND klient_id = ' . $firma_id . ' OR przewoznik_id = ' . $firma_id;
            break;
    }

    $sql = "SELECT 
                $kli_przew,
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
            
            WHERE  $gosc  $warunki ;";

    return BazaPg::sqlZapytanie(null, $sql);
}

//------------------------------------------------------------------------------
function zlaczDateGodz(&$data, $i, $poleWynik, $poleData, $poleGodz) {

    $data[$i][$poleWynik] = $data[$i][$poleData];

    if ($data[$i][$poleGodz] !== 'null')
        $data[$i][$poleWynik] .= ' ' . substr($data[$i][$poleGodz], 0, 5);

    unset($data[$i][$poleData]);
    unset($data[$i][$poleGodz]);
}

//------------------------------------------------------------------------------
// Tworzy warunki wyboru zleceń zamkniętych na podstawie pól wypełnionych w oknie 'okno_zlec_zamkn',
//  te warunki realizuje zapytanie SELECT do widoku sl_samochod_zlecenie.
function tworzWarunkiZlecZamkn(        
        $zlec_zamkn_nr_nasz = null, 
        $zlec_zamkn_nr_klienta = null, 
        $zlec_zamkn_od = null, 
        $zlec_zamkn_do = null, 
        $zlec_zamkn_klient = null, 
        $zlec_zamkn_przewoznik = null, 
        $zlec_zamkn_samochod = null, 
        $zlec_zamkn_naczepa = null, 
        $zlec_zamkn_kierowca = null, 
        $zlec_zamkn_spedytor = null
        ) {
    
    
    if ($zlec_zamkn_nr_nasz != null) {
        $warunki = " AND nr_zlec_naszego =  $zlec_zamkn_nr_nasz";
    }
    else if ($zlec_zamkn_nr_klienta != null) {
        $warunki = " AND nr_zlec_klienta =  $zlec_zamkn_nr_klienta";
    }
    else {
        if ($zlec_zamkn_od != null) {

            // Uwaga: kryterium wyboru zleceń zamkniętych wg okresu przyjmuję jako: okres od załadunku do rozładunku.
            // TODO => jeśli praktywa wykaże, że lepszym kryterium jest od otwarcia do zamknięcia monitorowania - przestawić
            //
            if ($grupa === 4) {
                $warunki = " AND przew_zal_data >= $zlec_zamkn_od AND przew_rozl_data <= $zlec_zamkn_do";
            }
            else {
                $warunki = " AND klient_zal_data >= $zlec_zamkn_od AND klient_rozl_data <= $zlec_zamkn_do";
            }
        }
        $warunki .= $zlec_zamkn_klient === null ? '' : " AND klient = '$zlec_zamkn_klient'";
        $warunki .= $zlec_zamkn_przewoznik === null ? '' : " AND przewoznik = '$zlec_zamkn_przewoznik'";
        $warunki .= $zlec_zamkn_samochod === null ? '' : " AND sam_nr_rej = '$zlec_zamkn_samochod'";
        $warunki .= $zlec_zamkn_naczepa === null ? '' : " AND nacz_nr_rej = '$zlec_zamkn_naczepa'";
        $warunki .= $zlec_zamkn_kierowca === null ? '' : " AND kierowca = '$zlec_zamkn_kierowca'";
        $warunki .= $zlec_zamkn_spedytor === null ? '' : " AND spedytorzy = '%$zlec_zamkn_spedytor%'";
    }

    return $warunki;
}