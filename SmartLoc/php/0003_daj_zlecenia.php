<?php

require '0000_baza_zapytania_proste.php';


//------------------------------------------------------------------------------
//session_start();
//$grupa_id = $_SESSION['grupa_id'];
//
//
//// pobranie zestawu danych zależnych od grupy i firmy użytkownika
//if ($grupa_id === 1 || $grupa_id === 2) {
//    $data = sqlSelect('',"public.sl_samochod_zlecenie");
//}
//else if ($grupa_id === 3 || $grupa_id === 4 || $grupa_id === 5) {
    $data = getOrdersAll();
//}
//else {
//    exit(1);
//}

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"zlecenia":' . $data . '}';

sendHttp($data);

//------------------------------------------------------------------------------
function getOrdersAll() {

//    $firma_id = $_SESSION['firma_id'];
//    $sql;
//    $kli_przew;
//
//    switch ($grupa_id) {
//
//        case 3:
//            $kli_przew = 'nr_zlec_klienta';
//            break;
//
//        case 4:
//            $kli_przew = 'nowa_wiadom';
//            break;
//
//        case 5:
//            $kli_przew = 'nr_zlec_klienta, nowa_wiadom';
//            break;
//    }

    $sql = "SELECT 
                klient, 
                kli_zlec_nr,
                
                zal_kli_start_data,
                zal_kli_start_godz,
                zal_kod_poczt,
                zal_miasto,
                zal_liczba_miejsc,
                
                rozl_kli_start_data,
                rozl_kli_start_godz,
                rozl_kod_poczt,
                rozl_miasto,
                rozl_liczba_miejsc,
                
                kli_cena, 
                kli_wal,
                
                przewoznik,
                
                nr_zlec_naszego,
                status,
                sped_kli,
                sped_auto
                
            FROM public.sl_zlecenie;";

    return BazaPg::sqlZapytanie(null, $sql);
}
