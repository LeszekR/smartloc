<?php
session_start();

//------------------------------------------------------------------------------
if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require $ROOT . '/php/database/database_simple_requests.php';

    $log_login = sanitizeText($_POST['log_login']);
    $log_haslo = sanitizePassword($_POST['log_haslo']);

    $uzytkownik = sprawdzLogowanie($log_login, $log_haslo);


    // błąd logowania
    if ($uzytkownik === false) {
        header("HTTP/1.1 401 Unauthorised");
    }

    // logowanie prawidłowe
    else {
        ob_clean();
        require $ROOT . '/php/webpage/smartloc.php';
    }
}

//------------------------------------------------------------------------------
function sprawdzLogowanie($log_login, $log_haslo) {

    $uzytkownik = sqlSelect('','smartloc.uzytkownik', 'imie, nazwisko, haslo, firma_id, grupa_id', "login=$1", array($log_login));

    if (password_verify($log_haslo, $uzytkownik['haslo'])) {
        
//        session_start();
        $_SESSION['grupa_id'] = (int)$uzytkownik['grupa_id'];
        $_SESSION['firma_id'] = (int)$uzytkownik['firma_id'];
        $_SESSION['imie'] = $uzytkownik['imie'];
        $_SESSION['nazwisko'] = $uzytkownik['nazwisko'];
        
        return $uzytkownik;
    }
    return false;
}
