<?php

//------------------------------------------------------------------------------
function pack($tablica) {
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
    /* prowizorka - usunąć */ $text = $zip;
    
    // sanitizing text from dangerous chars
    $text = sanitizeText($text);

    // transforming into table of many messages
    $messages = explode("^", $text);

    // telephone no extraction
    $telephone = $messages[0];
    $messages = array_slice($messages, 1);


    // adding removed redundant chars to every timestamp string
    // ==> ZROBIĆ ...
    // recreation of full x, y floats from received base and diffs
    // ==> ZROBIĆ ...
    // trasnforming messages into array
    
    $msg_array = [];
    foreach ($messages as $msg) {

        $type = substr($msg, 0, 1);
        $msg = substr($msg, 1);

        $msg = explode('*', $msg);

        // ==> DOKOŃCZYĆ - rekonstrukcja pełnych współrzędnych z bazy i przyrostu
        // recreation of lat & lng
        $msg[0] = (int)($msg[0]);
        $msg[1] = (float)$msg[1];
        
        // filling redundant zeroes in timestamp
        // ==> DOKOŃCZYĆ - rekonstrukcja pełnego timestamp z bazy i przyrostu
//        $msg[2] = (int)($msg[2] . '00');
        $msg[2] = (float)$msg[2];
        
        switch ($type) {

            case "p":
                break;

            case "w":
                break;

            case "i":
                break;

            case "z":
                break;
        }
        
        array_push($msg_array, [$m, $msg]);
    }

    return [$telephone, $msg_array];
}
