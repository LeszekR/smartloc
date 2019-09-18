<?php

//------------------------------------------------------------------------------
/**
 * Funkcja dekompresująca pozycje znajdujące się w przesłanej tablicy.
 *
 * @param array &$msgArray Tablica zawierająca kolejne pozycje
 * @param bool $positionSeries Flaga wskazująca, czy przesłana tablica
 *              zawiera serię pozycji lub czy wiadomość, do której dołączonotylko 1 pozycję,
 *              a oprócz niej inną treść. 
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function unpackPosition(&$msgArray, $positionSeries, $hasMsgId) {

    $n = count($msgArray);  //liczba elementów tablicy
    $k = 0;                 //bieżący indeks
    $startIndex = 0;


    // Jeśli ta wiadomość ma msgId to trzeba przesunąć iterator o 1, żeby
    // ustawić go na timestamp, który jest wówczas drugim elementem wiadomości.
    if ($hasMsgId) {
        $k = 1;
        $startIndex = 1;
    }

    checkPositionArray(array_slice($msgArray, $k));

    //==============Rozpakowanie pierwszego znacznika czasu====================
    decompressFirstTimeStamp($msgArray[$k]);
    //=========================================================================


    $k += 3;

    if ($n > 3) {

        while ($k + 2 < $n && $positionSeries) {

            //dekompresja czasu
            decompressTimestamp($msgArray[$k - 3], $msgArray[$k]);

            //dekompresja długości geograficznej
            decompressCoordinate($msgArray[$k - 2], $msgArray[$k + 1]);

            //dekompresja szerokości geograficznej
            decompressCoordinate($msgArray[$k - 1], $msgArray[$k + 2]);

            $k += 3;
        }
    }

    // Dodanie: 
    // - cyfr 55 na końcu uśredniających wartość znaków obciętych przy kompresji
    // - kropek dziesiętnych 
    if ($positionSeries) {
        for ($i = $startIndex + 1; $i < $n; $i += 3) {
            complementToSixDigits($msgArray[$i]);
            addDecimalPoint($msgArray[$i]);

            complementToSixDigits($msgArray[$i + 1]);
            addDecimalPoint($msgArray[$i + 1]);
        }
    }
    // Jeśli ta wiadomość to nie seria pozycji to:
    // - koordynaty zawierają kropki dziesiętne
    // - ale mogą również być puste.
    // 
    // Jeśli koordynaty są puste - zostaną zamienione na null przed zapisaniem 
    // do bazy w funkcji: receive_from_phone.recordPosition().
    // 
    // Jesli koordynaty są pełne to pełne są oba - aby to ustalic wystarczy sprawdzić pierwszy.
    // W takim przypadku zostaną uzupełnione o 0.000055 jw.
    else if ($msgArray[$startIndex + 1] != '') {
        complementToSixDigits($msgArray[$startIndex + 1]);
        complementToSixDigits($msgArray[$startIndex + 2]);
    }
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
        $length = strlen($current);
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
 * Funkcja dodająca do współrzędnej dwie cyfry 5, w celu
 * uzupełnienia jej do 6 miejsc po przecinku.
 *
 * @param string &$coordinate Aktualnie przetwarzana współrzędna geograficzna
 * @return void
 *
 * @since 28.09.2017
 * @version 1.0
 * @author Dominik Kreński <dominik.krenski@gmail.com>
 */
function complementToSixDigits(&$coordinate) {
    $complement = '55';
    $coordinate .= $complement;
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
function addDecimalPoint(&$coordinate) {
    $dot = '.';
    $coordinate = substr_replace($coordinate, $dot, -6, 0);
}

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
function packMsg($tablica) {
    // reduce all subsequent number-strings to differences-only in relation to the preceding one
    // ==> TODO: usunięcie 2 zer z każdego stringu z czasem ...
    // ==> TODO: przetworzenie tablicy na string ...
    /* ==> TODO - usunąć prowizorkę: */ $tekst = $tablica;

    // ==> TODO: zapakowanie w zip-a
    /* ==> TODO - usunąć prowizorkę: */ $zip = $tekst;

    return $zip;
}

//------------------------------------------------------------------------------
function unpackMsg($zip) {

    // unpacking the zip
    // ==> TODO: rozpakowanie zipa
    /* ==> TODO - usunąć prowizorkę: */ $text = $zip;

    return $text;
}

// Testing position array correctness
//==============================================================================
function checkPositionArray($msgArray) {
    $lonOk = checkErrorCoord($msgArray[1], 'longitude', $msgArray[0]);
    $latOk = checkErrorCoord($msgArray[2], 'latitude', $msgArray[0]);
    if (!$lonOk || !$latOk) {
        logErrorOther('Positions array: ' . printMsgArray($msgArray));
    }
}

//------------------------------------------------------------------------------
function printMsgArray($msgArr) {
    $msgString = '';
    $msg1 = '';
    $msg2 = '';
    $n = count($msgArr);  //liczba elementów tablicy
    for ($i = 0; $i < $n; $i += 3) {
        $msg1 = $i + 1 < $n ? $msgArr[$i + 1] : '';
        $msg2 = $i + 2 < $n ? $msgArr[$i + 2] : '';
        $msgString .= ' | ' . $msgArr[$i] . ',' . $msg1 . ',' . $msg2;
    }   
    return $msgString;
}

//------------------------------------------------------------------------------
function checkErrorCoord($coord, $type, $time) {
    $err = checkCoord($coord);
    if ($err) {
        $msg = 'Location from phone ';
        $coordName = ': ' . $type . ' ' . $coord . ', time ' . $time;
        logErrorOther($msg . $err . $coordName);
        return false;
    }
    return true;
}

//------------------------------------------------------------------------------
function checkCoord($coord) {
    if ($coord == '') {
        return 'has empty coordinate';
    }
//    if (!strpos($coord, '.')) {
//        return 'has no dot in it';
//    }
    if (strlen($coord) < 5) {
        return 'is too short';
    }
    if (strlen($coord) > 7) {
        return 'is too long';
    }
}
