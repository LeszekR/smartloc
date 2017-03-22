<?php

$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'utils/send_http_response.php';

//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (!isset($_POST['sam_nr_rej']) || empty($_POST['sam_nr_rej'])) {
        sendHttpResponse(400, 'blad_sms_aktyw');
}
else {

    require_once $ROOT . 'database/database_zapytania_gotowe.php';
    require_once $ROOT . '0003_slownik.php';
    require_once $ROOT . 'phone_msg/send_to_phone.php';

    $truckRegNo = sanitizeText($_POST['sam_nr_rej']);
    if (!$truckRegNo)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $phone = selTruckPhone($truckRegNo);
    if (!$phone)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $language = selPhoneLanguage($phone);
    $dictionary = dajSlownik(false, $language);
    $msg = $dictionary['sms_aktywacyjny'] . ' ' . getGlobalVar('url_instalacji_apk');

    sendToPhone($phone, $msg, 'sms');

    updActivSms(now(), $phone);
    sendHttpResponse(200, 'wyslano_sms_aktyw');
}
