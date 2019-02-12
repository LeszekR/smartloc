<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/sanitation.php';

//------------------------------------------------------------------------------
$kolory = array(
    "jestOkTlo"        => array("lightgreen",       "rgb(183,255,183)",     "rgb(255,183,255)",     "rgb(183,183,255)"),
    "ostrzezenieTlo"   => array("yellow",           "rgb(255,25 5,201)",    "rgb(255,201,255)",     "rgb(201,201,255)"),
    "alarmTlo"         => array("white",            "rgb(255,143,143)",     "rgb(255,176,255)",     "rgb(176,176,255)"),
    "nieaktTlo"        => array("rgb(222,255,225)", "rgb(225,255,225)",     "rgb(224,224,224)",     "rgb(224,224,224)"),
    "nieaktFront"      => array("gray",             "rgb(150,150,150)",        "rgb(150,150,150)",        "rgb(150,150,150)"),
    
    "przyTlo"          => array("linear-gradient(white, #e8e8e8)", "rgb(255,226,101)", "white", "white"),
    "przyTekst"        => array("black", "black", "black", "black"),
    
    "przyHoverTlo"     => array("linear-gradient(#ededed, #c8c8c8)", "rgb(246,199,0)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "przyHoverTekst"   => array("black", "black", "white", "white"),
    
    "przyActiveTlo"     => array("linear-gradient(#ededed, #c8c8c8)", "rgb(51,153,102)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "przyActiveTekst"   => array("black", "rgb(255,226,101)", "white", "white"),
    
    "szybaTlo"         => array("rgba(200,200,200,0.0)", "rgba(225,225,225,0.0)", "rgba(217,217,217,0.0)", "rgba(217,217,217,0.0)"),
    "oknoTlo"          => array("linear-gradient(#dbdbdb, #c4c4c4)", "rgb(166,192,173)", "rgb(230,217,230)", "rgb(217,217,230)"),
    "dialogTlo"        => array("rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)", "rgba(250,250,250,0.0)"),
    
    "samTlo"           => array("white",            "white",            "white",            "white"),
    "samWybrTlo"       => array("rgb(222,255,225)", "rgb(225,255,225)", "rgb(224,224,224)", "rgb(224,224,224)"),
    "samHoverTlo"      => array("rgb(202,236,205)", "rgb(239,255,239)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "samChkbTlo"       => array("rgb(255,183,183)", "rgb(255,183,183)", "rgb(255,183,183)", "rgb(255,183,183)"),
    
    "wiadWychTlo"      => array("rgb(202,236,205)", "rgb(225,255,255)", "rgb(243,243,243)", "rgb(243,243,243)"),
    "wiadPrzTlo"       => array("rgb(236,253,195)", "rgb(251,254,222)", "rgb(204,204,204)", "rgb(204,204,204)"),
    "wiadWychHoverTlo" => array("rgb(234,234,234)", "rgb(255,226,101)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "wiadPrzHoverTlo"  => array("rgb(234,234,234)", "rgb(255,226,101)", "rgb(173,173,173)", "rgb(173,173,173)"),
    "wiadWychWybrTlo"  => array("lightgray",        "rgb(133,209,133)", "white",            "white"),
    "wiadPrzWybrTlo"   => array("lightgray",        "rgb(133,209,133)", "white",            "white"),
    
    "zdjDuzeTlo"       => array("gray",             "rgb(102,102,102)", "rgb(102,102,102)", "rgb(102,102,102)"),
    
    "borderOknoKolor"  => array("#919191", "rgba(102,102,102,0.5)", "rgba(102,102,102,0.5)",    "rgba(102,102,102,0.5)"),
    "borderTabKolor"   => array("#e0e0e0", "lightgray",             "rgb(102,102,102)",         "rgb(102,102,102)"),
    
    "borderTabPx"      => array("1px solid", "1px solid", "1px solid", "1px solid"),
    "borderCienkiPx"   => array("1px solid", "1px solid", "1px solid", "1px solid"),
    "borderGrubyPx"    => array("1px solid", "1px solid", "2px solid", "1px solid")
);

//------------------------------------------------------------------------------
$kolor = null;

if (isset($_GET['kolor']) && $_GET['kolor'] !== "") {
    $kolor = sanitizeText($_GET['kolor']);
}
else if (isset($_COOKIE['kolor'])) {
    $kolor = sanitizeText($_COOKIE['kolor']);
}
else {
    $kolor = 1;
}
$kolor = intval($kolor);


//------------------------------------------------------------------------------
$plik = __DIR__ . '/../../css/0010_kolory.css';

$klucze = array_keys($kolory);

$plikGotowy = file_get_contents($plik);

for ($i = 0; $i < sizeof($kolory); $i++) {
    $old = $klucze[$i];
    $new = $kolory[$old][$kolor];

    if (strpos($new, 'gradient') !== false)
        $new = 'white; background: ' . $new;

    $plikGotowy = str_replace($old, $new, $plikGotowy);
}

//------------------------------------------------------------------------------
header('Content-Type: text/css');

setcookie('kolor', $kolor, -1, '/');
echo $plikGotowy;

