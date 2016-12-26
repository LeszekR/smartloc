<?php

$samochody = '{"samochody":""}';

$plik = '../dane/json/0001_dane_sam.json';

if (file_exists($plik))
    $samochody = file_get_contents($plik);

echo $samochody;

//------------------------------------------------------------------------------
function dajSamochodyZlecenia() {
    // pobranie z bazy 
    // - samochodów 
    // - do których przypisane są telefony
    // - razem z ich aktualnymi zleceniami
    
    
    // utworzenie JSON z pobranych danych
    
}




