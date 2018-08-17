<?php

session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));

require $ROOT . './src/php/utils/send_http_response.php';

if (isset($_POST['log_login']) && !empty($_POST['log_login'])) {

    require $ROOT . './src/php/database/database_ready_functions.php';
    require $ROOT . './src/php/utils/get_http_arg.php';
    require $ROOT . './src/php/utils/password_generator.php';
    require $ROOT . './src/php/mail/send_email.php';

    // Login użytkownika, dla którego ma zostać przywrócone hasło
    // TODO zamiast wywoływać tu w linii 9 isset - od razu zastosować getPost('log_login')
    // TODO przerobić getPost() i getGet() tak, żeby zamiast zwracać false od razu albo wysyłała komunikat do użytkownika o błędzie, albo logowała błąd
    $login = getPost('log_login', false, 'text');

    // Email użytkownika pobrany z bazy danych
    $email = selEmail($login);

    if ($email === false) {
        // TODO dodać do sendHttpRespnse() komunikat dla użytkownika, ze w bazie nie ma albo takiego loginu albo hasła
        sendHttpResponse(400);
    }

    // Wygenerowanie nowego hasła
    $newPassword = generateUserPassword();

    // Zaszyfrowanie hasła
    $options = [
        'cost' => 11,
        'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM),
    ];

    $hash = password_hash($newPassword, PASSWORD_BCRYPT, $options);
    updUserPass($login, $hash);

    // Wysłanie maila
    $dictionary = dajSlownik(false);
    $subject = $dictionary['nowe_haslo_mail_temat'];
    $body = $dictionary['nowe_haslo_mail_1'] . ': ';
    $body .= '&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp&nbsp<b>' . $newPassword . ':</b>';
    $body .= '<br><br>' . $dictionary['nowe_haslo_mail_2'];

    if (send_email('smtloc@gmail.com', $email, $subject, $body) === false) {
        sendHttpResponse(500, 'nowe_haslo_blad');
    }

    sendHttpResponse(200, 'nowe_haslo_ok');
}
else {
    // TODO - obsłużyć żądanie nowego hasła gdy nie ma loginu w POST
    sendHttpResponse(400, 'nowe_haslo_brak_login');
}