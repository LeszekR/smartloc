<?php

if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    require '0010_logowanie.php';

    $log_login = htmlspecialchars($_POST['log_login']);
    $log_haslo = htmlspecialchars($_POST['log_haslo']);


    // weryfikacja użytkownika nie powiodła się
    if (sprawdzLogowanie($log_login, $log_haslo) === false) {
        require '0003_daj_slownik.php';
        echo dajSlownik(false)['blad_logowania'];
    }

    // weryfikacja ok
    else {
        $imie = htmlspecialchars($_POST['imie']);
        $nazwisko = htmlspecialchars($_POST['nazwisko']);
        $firma_id = htmlspecialchars($_POST['firma_id']);
        $login = htmlspecialchars($_POST['login']);
        $haslo = htmlspecialchars($_POST['haslo']);
        $mail = htmlspecialchars($_POST['mail']);
        $grupa_id = htmlspecialchars($_POST['grupa_id']);

//        zapiszUzytk($imie, $nazwisko, $firma_id, $login, $haslo, $mail, $grupa_id);
  
        $options = [
            'cost' => 11,
            'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
        ];
        $hash = password_hash($haslo, PASSWORD_BCRYPT, $options);

        $kolumny = 'imie, nazwisko, firma_id, login, haslo, mail, grupa_id';
        $parametry = "$1, $2, $3, $4, $5, $6, $7";
        $wartosci = array($imie, $nazwisko, $firma_id, $login, $hash, $mail, $grupa_id);
        $ok = sqlInsert('', 'smartloc.uzytkownik', $kolumny, $parametry, $wartosci);
        
        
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

//------------------------------------------------------------------------------
//function zapiszUzytk($imie, $nazwisko, $firma_id, $login, $haslo, $mail, $grupa_id) {
//    
//}
