<?php

//------------------------------------------------------------------------------
function sprawdzLogowanie() {

    if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

        $log_login = sanitizeText($_POST['log_login']);
        $log_haslo = sanitizePassword($_POST['log_haslo']);

        $uzytkownik = selLogIn($log_login);

        if (password_verify($log_haslo, $uzytkownik['haslo'])) {
            return $uzytkownik;
        }
        return false;
    }
    return false;
}
