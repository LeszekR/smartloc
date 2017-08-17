<?php

function send_email($sender, $receiver, $subject, $body) {
    
    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));    
    require $ROOT . '/php/mail/PHPMailer/PHPMailerAutoload.php';
    
    $mail = new PHPMailer(true);
    
    // Wykorzystanie protokołu SMTP
    $mail->isSMTP();
    
    // Debugowanie (0 -> brak, 1 -> wiadomości ze strony klienta,
    // 2 -> wiadomości od serwera i klienta, 4 -> wszystkie informacje)
    // TODO - wersja produkcyjna - ustawić na 0
    $mail->SMTPDebug = 0;
    
    // Identyfikacja SMTP
    $mail->SMTPAuth = true;
    
    // Ustawienie systemu szyfrowania -> TLS
    $mail->SMTPSecure = 'tls';
    
    // Adres serwera SMTP
    $mail->Host = gethostbyname('tls://smtp.gmail.com');
    
    // Ustawienie portu serwera SMTP (587 -> wykorzystanie połączenia bezpiecznego TLS)
    $mail->Port = 587;
    
    // Nazwa użytkownika
    // TODO - przenieść ustawianie danych konfituracyjnych konta mail do pliku konfiguracyjnego
    $mail->Username = "smtloc@gmail.com";
    
    // Hasło użytkownika
    // TODO - przenieść ustawianie danych konfituracyjnych konta mail do pliku konfiguracyjnego
//    $mail->Password = "mozaRtopUs500!";
    $mail->Password = getenv('GMAIL_PASS');
//    $mail->Password = getenv('TEMP');
    
    $test = $mail->Password;

    
    $mail->CharSet = 'UTF-8';
    
    $mail->isHTML(true);
    
    $mail->SMTPAutoTLS = true;
//    $mail->From = $sender;
    $mail->addAddress($receiver);

    // TODO - przenieść ustawianie danych konfituracyjnych konta mail do pliku konfiguracyjnego
    $mail->setFrom($sender, "SmartLoc");    
    $mail->Subject = $subject;
    $mail->Body = $body;
    
    if (!$mail->send()) {
        return false;
    }
    
    return true;
}
