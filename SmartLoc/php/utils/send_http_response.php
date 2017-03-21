<?php

require '../0000_daj_slownik.php';

//------------------------------------------------------------------------------
function sendHttpResponse($status, $dictionaryKey, $terminate = true) {

    $dictionary = dajSlownik(false);
    $msg = $dictionary[$dictionaryKey];
    
    
    // header
    switch ($status) {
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
