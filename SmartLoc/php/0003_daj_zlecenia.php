<?php

require '0000_baza_zapytania_proste.php';


//------------------------------------------------------------------------------
$data = getOrdersAll();

$data = json_encode($data);
$data = str_replace('null', '""', $data);
$data = '{"zlecenia":' . $data . '}';

sendHttp($data);

//------------------------------------------------------------------------------
function getOrdersAll() {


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
