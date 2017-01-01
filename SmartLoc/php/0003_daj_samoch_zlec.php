<?php

require '0000_baza_zapytania_proste.php';

//------------------------------------------------------------------------------
$dane = sqlSelect("public.sl_samochod_zlecenie");
$dane = json_encode($dane);
//$dane = tworzJSON($dane);
$dane = str_replace('null', '""', $dane);
$dane = '{"samochody":' . $dane . '}';
echo $dane;






