<?php

if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    require '0000_baza_zapytania_proste.php';

    $log_login = htmlspecialchars($_POST['log_login']);
    $log_haslo = htmlspecialchars($_POST['log_haslo']);

    if (sprawdzLogowanie($log_login, $log_haslo)) {

        $imie = htmlspecialchars($_POST['imie']);
        $nazwisko = htmlspecialchars($_POST['nazwisko']);
        $firma_id = htmlspecialchars($_POST['firma_id']);
        $login = htmlspecialchars($_POST['login']);
        $haslo = htmlspecialchars($_POST['haslo']);
        $mail = htmlspecialchars($_POST['mail']);
        $grupa_id = htmlspecialchars($_POST['grupa_id']);

        zapiszUzytk($imie, $nazwisko, $firma_id, $login, $haslo, $mail, $grupa_id);
    }
    else {
        require '0003_daj_slownik.php';
        echo dajSlownik(false)['blad_logowania'];
    }
}

//------------------------------------------------------------------------------
function sprawdzLogowanie($log_login, $log_haslo) {
    $hash = sqlSelect('smartloc.uzytkownik', 'haslo', "login='$log_login'");
    return password_verify($log_haslo, $hash);
}

//------------------------------------------------------------------------------
function zapiszUzytk($imie, $nazwisko, $firma_id, $login, $haslo, $mail, $grupa_id) {

    $options = [
        'cost' => 11,
        'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
    ];
    $hash = password_hash($haslo, PASSWORD_BCRYPT, $options);

    sqlInsert('smartloc.uzytkownik', 'imie, nazwisko, firma_id, login, haslo, mail, grupa_id', "'" . $imie . "', " .
            "'" . $nazwisko . "', " .
            "'" . $firma_id . "', " .
            "'" . $login . "', " .
            "'" . $hash . "', " .
            "'" . $mail . "', " .
            $grupa_id);
}
