<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'database\database_simple_requests.php';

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
$data = json_encode($data);
$data = '{"kontrahenci":' . $data . '}';
echo $data;




