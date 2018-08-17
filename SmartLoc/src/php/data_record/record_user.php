<?php

if (isset($_POST['log_haslo']) && !empty($_POST['log_haslo'])) {

    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require $ROOT . './src/php/database/database_ready_functions.php';
    require $ROOT . './src/php/log_in/log_in_verify.php';
    require $ROOT . './src/php/utils/get_http_arg.php';
//    require $ROOT . './src/php/utils/dictionary.php';

    $user = sprawdzLogowanie();


    // błąd autoryzacji (logowania)
    if ($user === false) {
        require $ROOT . './src/php/utils/send_http_response.php';
        sendHttpResponse(401, 'blad_logowania');
    }

    // autoryzacja prawidłowa
    else {
        $imie = getPost('imie');
        $nazwisko = getPost('nazwisko');
        $firma_id = getPost('firma_id');
        $mail = getPost('mail');
        $grupa_id = getPost('grupa_id');

        $login_nowy = getPost('login', false);
        $haslo_nowe = getPost('haslo', false, 'password');
        
        // TODO sprawdzić czy taki login nie jest juz zapisany - odrzucić żądanie i wysłac komunikat użytkownikowi jeśli jest

        $log_login = getPost('log_login');

        $options = [
            'cost' => 11,
            'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
        ];
        $hash = password_hash($haslo_nowe, PASSWORD_BCRYPT, $options);

        $ok = false;
        $daneUzytk = '';

        if ($imie === '') {
            updLoginPass($log_login, $login_nowy, $hash);
            $daneUzytk = '- ' . $login_nowy . '<br>- ' . $haslo_nowe;
            $ok = true;
        }
        else {
            $ok = insUser($imie, $nazwisko, $firma_id, $login_nowy, $hash, $mail, $grupa_id);
            $daneUzytk = '<br>- ' . $imie . '<br>- ' . $nazwisko . '<br>- ' . $login_nowy . '<br>- ' . $haslo_nowe;
        }


        // komunikat dla użytkownika o rezultacie zapisu
        require $ROOT . './src/php/utils/dictionary.php';
        $slownik = dajSlownik(false);
        if (ob_get_contents()) ob_end_clean();
        if ($ok) {
            echo $slownik['zapis_uzytk_ok'] . '<br>' . $daneUzytk;
        }
        else {
            echo $slownik['zapis_uzytk_blad'] . '<br>' . $daneUzytk;
        }
    }
}
