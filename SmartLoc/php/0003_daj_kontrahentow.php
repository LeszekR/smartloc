<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$sql = "SELECT DISTINCT id, nazwa
        FROM 
            (SELECT klient_id AS id, klient AS nazwa
            FROM sl_zlecenie) kli

        UNION 
            SELECT przewoznik_id, przewoznik_skrot AS nazwa
            FROM public.sl_samochod

        ORDER BY nazwa;
        ";
        
$dane = BazaPg::sqlZapytanie(null, $sql);
$dane = json_encode($dane);
$dane = '{"kontrahenci":' . $dane . '}';
echo $dane;




