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
    /* prowizorka - usunąć */ $text = $zip;

    // transforming into table of many messages
    $messages = explode("^", $text);

    // telephone no extraction
    $phone = $messages[0];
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

        // filling redundant zeroes in timestamp
//        $msg[0] =  ... ==> DOKOŃCZYĆ - rekonstrukcja pełnego timestamp z bazy i przyrostu
//        $msg[0] = (int)($msg[0] . '00');
        $msg[0] = (int) ($msg[0]);

        // ==> DOKOŃCZYĆ - rekonstrukcja pełnych współrzędnych z bazy i przyrostu
        // recreation of lat & lng - adding reduced redundant parts
        $msg[1] = (float) $msg[1];
        $msg[2] = (float) $msg[2];

        // sanitizing text from dangerous chars
        switch ($type) {

            // complete text message
            case "w":
                $msg[3] = sanitizeText($msg[3]);
                break;

            // part of divided text message
            case "s":
                $msg[5] = sanitizeText($msg[5]);
                break;

            // text with picture
            case "z":
                $msg[3] = sanitizeText($msg[3]);
                break;
        }

        array_push($msg_array, [$type, $msg]);
    }

    return [$phone, $msg_array];
}
