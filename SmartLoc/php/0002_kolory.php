<?php

$kolory = array(
    "statusOkTlo"=>array("lightgreen","rgb(183,255,183)","rgb(183,255,183)"),
    "ostrzezenieTlo"=>array("yellow","rgb(255,255,201)","rgb(255,255,201)"),
    "alarmTlo"=>array("pink","rgb(255,209,209)","rgb(255,176,163)"),
    //
    "przyTlo"=>array("white","rgb(225,255,225)","white"),
    "przyBorder"=>array("gray","rgb(102,102,102)","rgb(102,102,102)"),
    "przyTekst"=>array("black","black","black"),
    "przyHoverTlo"=>array("#4CB000","rgb(51.153.102)","rgb(173,173,173)"),
    "przyHoverTekst"=>array("white","rgb(225,255,225)","white"),
    //
    "oknoTlo"=>array("rgb(166,192,173)","rgb(166,192,173)","rgb(217,217,217)"),
    "oknoBorder"=>array("gray","rgb(102,102,102)","rgb(102,102,102)"),
    //
    "samTlo"=>array("white","white","white"),
    "samBorder"=>array("gray","gray","rgb(102,102,102)"),
    "samWybrTlo"=>array("rgb(222,255,225)","rgb(225,255,225)","rgb(224,224,224)"),
    "samHoverTlo"=>array("rgb(202,236,205)","rgb(239,255,239)","rgb(173,173,173)"),
    //
    "wiadWychTlo"=>array("rgb(202,236,205)","rgb(225,255,255)","rgb(243,243,243)"),
    "wiadPrzychTlo"=>array("rgb(236,253,195)","rgb(251,254,222)","rgb(204,204,204)"),
    "wiadHoverTlo"=>array("rgb(234,234,234)","rgb(239,255,239)","rgb(173,173,173)"),
    "wiadWybrTlo"=>array("lightgray","rgb(133,209,133)","white"),
    "wiadWybrBorder"=>array("gray","rgb(102,102,102)","rgb(102,102,102)"),
    //
    "zdjDuzeTlo"=>array("gray","rgb(102,102,102)","rgb(102,102,102)")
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

