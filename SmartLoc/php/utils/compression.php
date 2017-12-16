<?php

//------------------------------------------------------------------------------
/**
 * Funkcja dodająca do pierwszego znacznika czasu w tablicy dwie cyfry 5, w celu
 * uzupełnienia go do 10 cyfr.
 *
 * @param string &$timestamp Pierwszy znacznik czasu w tablicy
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function decompressFirstTimeStamp(&$timestamp) {
    $timestampComplement = '55';
    $timestamp .= $timestampComplement;
}

//------------------------------------------------------------------------------
/**
 * Funkcja dekompresująca kolejny znacznik czasu w tablicy.
 *
 * @param string $previousTimestamp Poprzedni znacznik czasu w tablicy
 * @param string &$currentTimestamp Aktualnie dekompresowany znacznik
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function decompressTimestamp($previousTimestamp, &$currentTimestamp) {
    $length = strlen($currentTimestamp);
    $currentTimestamp = substr_replace($previousTimestamp, $currentTimestamp, -2 - $length, $length);
}

//------------------------------------------------------------------------------
/**
 * Funkcja dekompresująca kolejną współrzędną geograficzną w tablicy.
 *
 * @param $previousCoordinate Poprzednia współrzędna geograficzna w tablicy
 * @param &$currentCoordinate Aktualnie dekompresowana współrzędna geograficzna
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function decompressCoordinate($previousCoordinate, &$currentCoordinate) {

    $firstChar = substr($currentCoordinate, 0, 1);
    $secondChar = substr($currentCoordinate, 1, 1);


    // jest znak !  -> tzn., że współrzędna została przysłana w całości, 
    // więc trzeba zachować ją bez zmian, usuwając jedynie ewentualny znak +
    if ($secondChar === '!') {
        $currentCoordinate = str_replace('+', '', $currentCoordinate);
        $currentCoordinate = str_replace('!', '', $currentCoordinate);
    }

    // współrzędna nadeszła w postaci skompresowanej
    else {

        // usunięcie wszystkich znaków innych niż cyfry
        // -> uzyskujemy czystą końcówkę nowej współrzędnej
        $current = $currentCoordinate;
        $current = str_replace('+', '', $current);
        $current = str_replace('-', '', $current);

        // wymiana końcówki poprzedniej współrzędnej na nową
        $length = strlen($currentCoordinate);
        $current = substr_replace($previousCoordinate, $current, -$length);
        
        // jeśli trzeba - zmiana znaku odziedziczonego po poprzedniej współrzędnej
        if ($firstChar === '+') {
            $current = str_replace('-', '', $current);
        }
        else if ($firstChar === '-') {
            $current = '-' . $current;
        }
        
        // przekazanie uzyskanej współrzędnej
        $currentCoordinate = $current;
    }
 }

//------------------------------------------------------------------------------
/**
 * Funkcja dodająca kropkę dziesiętną do współrzędnej geograficznej.
 *
 * @param string &$coordinate Aktualnie przetwarzana współrzędna geograficzna
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function addDecimalPointAndComplementToSixDigits(&$coordinate) {
    $dot = '.';
    $complement = '55';

    $coordinate .= $complement;
    $coordinate = substr_replace($coordinate, $dot, -6, 0);
}

//------------------------------------------------------------------------------
/**
 * Funkcja dekompresująca pozycje znajdujące się w przesłanej tablicy.
 *
 * @param array &$msgArray Tablica zawierająca kolejne pozycje
 * @param bool $onlyUnpackFirstPosition Flaga wskazująca, czy przesłana tablica
 *              zawiera serię pozycji czy to wiadomość zawierająca tylko 1 pozycję,
 *              a oprócz niej inną treść 
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function unpackPosition(&$msgArray, $onlyUnpackFirstPosition = false, $fillTail = true) {

    $n = count($msgArray);  //liczba elementów tablicy
    $k = 0;                 //bieżący indeks
    $startIndex = 0;

    if ($onlyUnpackFirstPosition) {
        $k = 1;
        $startIndex = 1;
    }

    //==============Rozpakowanie pierwszego znacznika czasu====================
    decompressFirstTimeStamp($msgArray[$k]);
    //=========================================================================

    $k += 3;

    if ($n > 3) {

        do {
            //dekompresja czasu
            decompressTimestamp($msgArray[$k - 3], $msgArray[$k]);

            //dekompresja długości geograficznej
            decompressCoordinate($msgArray[$k - 2], $msgArray[$k + 1]);

            //dekompresja szerokości geograficznej
            decompressCoordinate($msgArray[$k - 1], $msgArray[$k + 2]);

            $k += 3;
        }
        while ($k + 2 < $n && !$onlyUnpackFirstPosition);
    }

    // Dodanie kropek dziesiętnych
    // pozycja dla wiadomości może mieć puste koordynaty - wywołuje tę funkcję z fillTail = false
    // - jesli koordynaty są pełne (wystarczy sprawdzić pierwszy) - zostaną uzupełnione o 0.000055
    // - jesli są puste - zostaną zamienione na null przed zapisaniem do bazy w receive_from_phone.recordPosition(...)
    if ($fillTail || $msgArray[$i] != '') {
        for ($i = $startIndex + 1; $i < $n; $i += 3) {
            addDecimalPointAndComplementToSixDigits($msgArray[$i]);
            addDecimalPointAndComplementToSixDigits($msgArray[$i + 1]);
        }
    }
}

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
/*function unpackPosition(&$msgArr, $hasMsgId = false) {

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
}*/
