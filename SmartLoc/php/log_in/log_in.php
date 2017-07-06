<?php

session_start();

//------------------------------------------------------------------------------
$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));

require $ROOT . '/php/database/database_ready_functions.php';
require $ROOT . '/php/log_in/log_in_verify.php';
$uzytkownik = sprawdzLogowanie();

// błąd logowania
if ($uzytkownik === false) {
    require $ROOT . '/php/utils/send_http_response.php';
    sendHttpResponse(401, 'blad_logowania');
}

// logowanie prawidłowe
else {
    $_SESSION['grupa_id'] = (int) $uzytkownik['grupa_id'];
    $_SESSION['firma_id'] = (int) $uzytkownik['firma_id'];
    $_SESSION['imie'] = $uzytkownik['imie'];
    $_SESSION['nazwisko'] = $uzytkownik['nazwisko'];

    ob_clean();

    require $ROOT . '/php/webpage/smartloc.php';
}


////------------------------------------------------------------------------------
////function sprawdzLogowanie($log_login, $log_haslo) {
//function sprawdzLogowanie() {
//
//    if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {
//
//        global $ROOT;
//        require $ROOT . '/php/database/database_ready_functions.php';
//
//        $log_login = sanitizeText($_POST['log_login']);
//        $log_haslo = sanitizePassword($_POST['log_haslo']);
//
////        $uzytkownik = sqlSelect('', 'smartloc.uzytkownik', 'imie, nazwisko, haslo, firma_id, grupa_id', "login=$1", array($log_login));
//        $uzytkownik = selLogIn($log_login);
//
//        if (password_verify($log_haslo, $uzytkownik['haslo'])) {
//            return $uzytkownik;
//        }
//        return false;
//    }
//    return false;
//}
