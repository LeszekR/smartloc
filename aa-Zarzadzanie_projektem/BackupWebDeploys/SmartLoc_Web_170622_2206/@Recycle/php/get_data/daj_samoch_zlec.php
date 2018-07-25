<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_simple_requests.php';


//------------------------------------------------------------------------------
//session_start();
$grupa_id = $_SESSION['grupa_id'];


// pobranie zestawu danych zależnych od grupy i firmy użytkownika
if ($grupa_id === 1 || $grupa_id === 2) {
    $data = sqlSelect('',"public.sl_samochod_zlecenie");
}
else if ($grupa_id === 3 || $grupa_id === 4 || $grupa_id === 5) {
    $data = dajZleceniaWybrane($grupa_id);
}
else {
    exit(1);
}

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"samochody":' . $data . '}';

sendHttp($data);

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
                zalad_termin,
                rozlad_termin,
                prz_zalad_termin,
                prz_rozlad_termin,
                ost_poz_x,
                ost_poz_y,
                czas_dojazdu
            FROM public.sl_samochod_zlecenie
            WHERE klient_id = $firma_id;";

    return BazaPg::sqlZapytanie(null, $sql);
}
