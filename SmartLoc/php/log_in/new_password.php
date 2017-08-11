<?php

session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));

require $ROOT . '/php/utils/send_http_response.php';

if (isset($_POST['log_login']) && !empty($_POST['log_login'])) {

    require $ROOT . '/php/database/database_ready_functions.php';
    require $ROOT . '/php/utils/get_http_arg.php';
    require $ROOT . '/php/utils/password_generator.php';
    require $ROOT . '/php/mail/send_email.php';

    // Login użytkownika, dla którego ma zostać przywrócone hasło
    $login = getPost('log_login', false, 'text');

    // Email użytkownika pobrany z bazy danych
    $email = selEmail($login);

    if ($email === false) {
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
    //TODO pobrać ze słownika
    $subject = 'Nowe hasło';
    $body = "<b>Tymczasowe hasło:</b> $newPassword";

    if (send_email('smtloc@gmail.com', $email, $subject, $body) === false) {
        sendHttpResponse(500, 'now_haslo_blad');
    }

    sendHttpResponse(200, 'nowe_haslo_ok');

    ob_flush();
}
else {
    // TODO - obsłużyć żądanie nowego hasła gdy nie ma loginu w POST
    sendHttpResponse(400, 'nowe_haslo_brak_login');
    ob_flush();
}