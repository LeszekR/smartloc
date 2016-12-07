<?php

//$kolory = array(
//    "tlo" => 6,
//    'wrsz_hover' => 7,
//    'wrsz_zaznacz' => array(8, 90)
//);
//
//$tlo = $kolory['tlo'];
//$zazn = $kolory['wrsz_zaznacz'][1];
//
//$kolor = htmlspecialchars($_GET['kolor']);

$plik = "../css/0010_kolory.css";

echo file_get_contents($plik);

