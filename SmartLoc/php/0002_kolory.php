<?php

$kolory = array(
    "tloOkna"=>array('lightgray', 'lightgreen', 11),
    'wrsz_hover'=>array(7, 9, 23),
    'wrsz_zaznacz'  => array(8, 90)
);

//------------------------------------------------------------------------------
$kolor = intval(htmlspecialchars($_GET['kolor']));


//------------------------------------------------------------------------------
$plik = "../css/0010_kolory.css";

$klucze = array_keys($kolory);

$plikGotowy = file_get_contents($plik);

for ($i = 0; $i < sizeof($kolory); $i++) {
    $old = $klucze[$i];
    $new = $kolory[$old][$kolor];
    $plikGotowy = str_replace($old, $new, $plikGotowy);
}

//------------------------------------------------------------------------------
header('Content-Type: text/css');

echo $plikGotowy;

