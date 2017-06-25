<?php

session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_simple_requests.php';


//------------------------------------------------------------------------------
$grupa_id = $_SESSION['grupa_id'];


// pobranie zestawu danych zależnych od grupy i firmy użytkownika
$data = '';
if ($grupa_id === 1 || $grupa_id === 2) {
    $data = sqlSelect('', "public.sl_samochod_zlecenie");
}
else if ($grupa_id === 3 || $grupa_id === 4 || $grupa_id === 5) {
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
function dajZleceniaWybrane($grupa_id) {

    $firma_id = $_SESSION['firma_id'];
    $sql;
    $kli_przew;

    switch ($grupa_id) {

        case 3:
            $kli_przew = 'nr_zlec_klienta';
            break;

        case 4:
            $kli_przew = 'nowa_wiadom';
            break;

        case 5:
            $kli_przew = 'nr_zlec_klienta, nowa_wiadom';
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
            WHERE klient_id = $firma_id;";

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
