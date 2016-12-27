<?php

require '0000_baza_zapytania_proste.php';

//$samochody = '{"samochody":""}';
//
//$plik = '../dane/json/0001_dane_sam.json';
//
//if (file_exists($plik))
//    $samochody = file_get_contents($plik);
//
//echo $samochody;

$dane = sqlSelect("public.sl_samochody_zlecenia");
$dane = json_encode($dane);
$dane = str_replace('null', '""', $dane);
$dane = '{"samochody":' . $dane . '}';
echo $dane;






