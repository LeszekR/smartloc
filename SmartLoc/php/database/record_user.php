<?php

if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    require $ROOT . '/php/log_in/log_in.php';

    $log_login = sanitizeText($_POST['log_login']);
    $log_haslo = sanitizePassword($_POST['log_haslo']);


    // weryfikacja użytkownika nie powiodła się
    if (sprawdzLogowanie($log_login, $log_haslo) === false) {
        require $ROOT . '/php/utils/dictionary.php';
        echo dajSlownik(false)['blad_logowania'];
    }

    // weryfikacja ok
    else {
        $imie = sanitizeText($_POST['imie']);
        $nazwisko = sanitizeText($_POST['nazwisko']);
        $firma_id = sanitizeText($_POST['firma_id']);
        $login = sanitizeText($_POST['login']);
        $haslo = sanitizePassword($_POST['haslo']);
        $mail = sanitizeText($_POST['mail']);
        $grupa_id = sanitizeText($_POST['grupa_id']);

        $options = [
            'cost' => 11,
            'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
        ];
        $hash = password_hash($haslo, PASSWORD_BCRYPT, $options);

        $kolumny = 'imie, nazwisko, firma_id, login, haslo, mail, grupa_id';
        $wartosci = array($imie, $nazwisko, $firma_id, $login, $hash, $mail, $grupa_id);
        $ok = sqlInsert('', 'smartloc.uzytkownik', $kolumny, $wartosci);
        
        
        // komunikat dla użytkownika o rezultacie zapisu
        $slownik = dajSlownik(false);
        ob_clean();
        if($ok) {
            echo $slownik['zapis_uzytk_ok'];
        }
        else {
            echo $slownik['zapis_uzytk_blad'];
        }
    }
}
