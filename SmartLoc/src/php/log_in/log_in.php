<?php

session_start();

//------------------------------------------------------------------------------
$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));

require $ROOT . './src/php/database/database_ready_functions.php';
require $ROOT . './src/php/log_in/log_in_verify.php';
$uzytkownik = sprawdzLogowanie();

// błąd logowania
if ($uzytkownik === false) {
    require $ROOT . './src/php/utils/send_http_response.php';
    sendHttpResponse(401);
}

// logowanie prawidłowe
else {
    $_SESSION['grupa_id'] = (int) $uzytkownik['grupa_id'];
    $_SESSION['firma_id'] = (int) $uzytkownik['firma_id'];
    $_SESSION['imie'] = $uzytkownik['imie'];
    $_SESSION['nazwisko'] = $uzytkownik['nazwisko'];

    if (ob_get_contents()) ob_end_clean();
    
    require $ROOT . './src/php/webpage/smartloc.php';
}
