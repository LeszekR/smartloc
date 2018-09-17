<?php

function send_email($sender, $receiver, $subject, $body) {
    
    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));    
    require __DIR__ . '/../mail/PHPMailer/PHPMailerAutoload.php';
    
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
    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    $ini = parse_ini_file(__DIR__ . '/../../conf/smartloc.ini');
    
    $mail->Username = $ini['mail_addr'];
    $mail->setFrom($sender, $ini['mail_author']);    
    
    // Hasło użytkownika
    $mail->Password = getenv('PASS_GMAIL');
    
    $mail->CharSet = 'UTF-8';
    
    $mail->isHTML(true);
    
    $mail->SMTPAutoTLS = true;
    $mail->addAddress($receiver);

    $mail->Subject = $subject;
    $mail->Body = $body;
    
    if (!$mail->send()) {
        return false;
    }
    
    return true;
}
