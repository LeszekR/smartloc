<?php

//------------------------------------------------------------------------------
function packMsg($tablica) {
    // reduce all subsequent number-strings to differences-only in relation to the preceding one
    // ==> ZROBIĆ: usunięcie 2 zer z każdego stringu z czasem ...
    // ==> ZROBIĆ: przetworzenie tablicy na string ...
    /* ==> prowizorka */ $tekst = $tablica;

    // ==> ZROBIĆ: zapakowanie w zip-a
    /* ==> prowizorka */ $zip = $tekst;

    return $zip;
}

//------------------------------------------------------------------------------
function unpackMsg($zip) {

    // unpacking the zip
    // ==> ZROBIĆ: rozpakowanie zipa
    /* ==> prowizorka */ $text = $zip;

    return $text;
}

//------------------------------------------------------------------------------
function unpackPosition(&$msgArr, $hasMsgId = false) {

    $n = count($msgArr);  // ilość pozycji w tablicy

    $k = 0;  // indeks bieżącego elementu

    $dot = '.';  // kropka dziesiętna do wstawienia we współrzędnych geograficznych pierwszej przesłanej pozycji
    $timestampComplement = '55';  // ciąg, który należy dopisać do czasu, aby odtworzyć oryginalną wartość

    // first index is different when there is message id in $msgArr
    if ($hasMsgId) {
        $k = 1;
    }
    
    do {
        // ==> DOKOŃCZYĆ: uzupełnić redundantne ostatnie 2 znaki czasu 5-kami
        // ==> DOKOŃCZYĆ: rekonstrukcja pełnego timestamp z bazy i przyrostu
//        $msg[0 + $k] =  ... 
//        $msg[0 + $k] = (int)($msg[0 + $k] . '55');
        $msgArr[0 + $k] = (int) ($msgArr[0 + $k]);

        // ==> DOKOŃCZYĆ: rekonstrukcja pełnych współrzędnych z bazy i przyrostu
        // recreate lat & lng - add reduced redundant parts
        $msgArr[1 + $k] = (float) $msgArr[1 + $k];
        $msgArr[2 + $k] = (float) $msgArr[2 + $k];

        $k += 3;
    }
    while ($k + 2 < $n && !$hasMsgId);
}
