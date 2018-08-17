<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/database/database_simple_requests.php';

//------------------------------------------------------------------------------
$sql = "SELECT DISTINCT id, nazwa
        FROM 
            (SELECT klient_id AS id, klient AS nazwa
            FROM sl_zlecenie) kli

        UNION 
            SELECT przewoznik_id, przewoznik AS nazwa
            FROM public.sl_samochod

        ORDER BY nazwa;
        ";
        
$data = BazaPg::sqlZapytanie(null, $sql);
echo makeJson($data, 'kontrahenci');



