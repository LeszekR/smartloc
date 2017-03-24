<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'database\database_ready_functions.php';
require $ROOT . 'utils\send_http_response.php';
require $ROOT . 'utils\compression.php';
require $ROOT . 'utils\dictionary.php';


//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (!isset($_POST['sam_nr_rej']) || empty($_POST['sam_nr_rej'])) {
    sendHttpResponse(400, 'blad_sms_aktyw');
}
else {
    require $ROOT . 'msg_phone\send_to_phone.php';

    $truckRegNo = sanitizeText($_POST['sam_nr_rej']);
    if (!$truckRegNo)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $phone = selTruckPhone($truckRegNo);
    if (!$phone)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $language = selPhoneLanguage($phone);
    $dictionary = dajSlownik(false);
    $msg = $dictionary['sms_aktywujacy'] . ' ' . getGlobalVar('url_instalacji_apk');

    sendToPhone($phone, $msg, 'sms');

    updActivSms(time(), $phone);
    sendHttpResponse(200, 'wyslano_sms_aktyw');
}
