<?php

require_once $ROOT . 'database/database_engine.php';
require $ROOT . '0000_daj_slownik.php';

//------------------------------------------------------------------------------
function sendHttpResponse($status, $dictionaryKey, $terminate = true) {

    $dictionary = dajSlownik(false);
    $msg = $dictionary[$dictionaryKey];
    
    
    // header
    switch ($status) {

        /* dodać wszystkie potrzebne headery w miarę ich pojawiania się w programie */

        case 400:
            header('HTTP/1.1 400 Bad Request');
            break;
        case 401:
            header('HTTP/1.1 401 Unauthorised');
            break;
    }

    // log error message
    if ($status >= 400) {
        logError('ERROR: HTTP status ' . $status . '; msg:' . $msg);

        // end program
        if ($terminate) {
            exit(1);
        }
    }

    // send http response
    echo $msg;
}
