<?php

//------------------------------------------------------------------------------
if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    require '0000_baza_zapytania_proste.php';

    $log_login = htmlspecialchars($_POST['log_login']);
    $log_haslo = htmlspecialchars($_POST['log_haslo']);

    if (sprawdzLogowanie($log_login, $log_haslo)) {
        ob_clean();
        require 'smartloc.php';
    }
    else {
        require '0003_daj_slownik.php';
        header("HTTP/1.1 401 " . dajSlownik(false)['blad_logowania']);
    }
}

//------------------------------------------------------------------------------
function sprawdzLogowanie($log_login, $log_haslo) {
    $hash = sqlSelect('smartloc.uzytkownik', 'haslo', "login='$log_login'");
    return password_verify($log_haslo, $hash);
}
