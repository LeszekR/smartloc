<?php

//------------------------------------------------------------------------------
if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

//    require htmlspecialchars($_SERVER['DOCUMENT_ROOT']) . '/php/0000_baza_zapytania_proste.php';
    require './0000_baza_zapytania_proste.php';

    $log_login = htmlspecialchars($_POST['log_login']);
    $log_haslo = htmlspecialchars($_POST['log_haslo']);

    $uzytkownik = sprawdzLogowanie($log_login, $log_haslo);


    // logowanie prawidłowe
    if ($uzytkownik !== false) {

        session_start();
        $_SESSION['grupa_id'] = (int)$uzytkownik['grupa_id'];
        $_SESSION['firma_id'] = (int)$uzytkownik['firma_id'];

        ob_clean();
        require './smartloc.php';
    }

    // błąd logowania
    else {
        require './0003_daj_slownik.php';
        header("HTTP/1.1 401 Unauthorised");
    }
}

//------------------------------------------------------------------------------
function sprawdzLogowanie($log_login, $log_haslo) {

    $uzytkownik = sqlSelect('smartloc.uzytkownik', 'haslo, firma_id, grupa_id', "login=$1", array($log_login));

    if (password_verify($log_haslo, $uzytkownik['haslo'])) {
        return $uzytkownik;
    }
    return false;
}
