<?php

//------------------------------------------------------------------------------
function packMsg($tablica) {
    // redukcja wszystkich kolejnych liczb do przyrostów względem poprzednika
    // ==> ZROBIĆ ...
    // usunięcie 2 zer z każdego stringu z czasem
    // ==> ZROBIĆ ...
    // przetworzenie tablicy na string
    // ==> ZROBIĆ ...
    // $tekst = ...
    /* prowizorka - usunąć */ $tekst = $tablica;

    // zapakowanie w zip-a
    // ==> ZROBIĆ ...
    /* prowizorka - usunąć */ $zip = $tekst;

    return $zip;
}

//------------------------------------------------------------------------------
function unpackMsg($zip) {

    // unpacking the zip
    // ==> ZROBIĆ ...
    /*prowizorka*/ $text = $zip;

    return $text;
}

//------------------------------------------------------------------------------
function unpackPositions($msg) {

    $n = count($msg);
    $k = 0;

    while ($k < $n) {
        // ==> UZUPEŁNIĆ: rozpakowanie serii pozycji przez dodanie redundantnych znaków

//         // fill redundant 2 final fives in timestamp
//        $msg[0 + $k] =  ... ==> DOKOŃCZYĆ - rekonstrukcja pełnego timestamp z bazy i przyrostu
//        $msg[0 + $k] = (int)($msg[0 + $k] . '55');
        $msg[0 + $k] = (int) ($msg[0 + $k]);

        // ==> DOKOŃCZYĆ - rekonstrukcja pełnych współrzędnych z bazy i przyrostu
        // recreate lat & lng - add reduced redundant parts
        $msg[1 + $k] = (float) $msg[1 + $k];
        $msg[2 + $k] = (float) $msg[2 + $k];

        $k += 3;
    }
}
