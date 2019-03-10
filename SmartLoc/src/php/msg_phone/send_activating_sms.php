<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../utils/send_http_response.php';


//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (!isset($_POST['sam_nr_rej']) || empty($_POST['sam_nr_rej'])) {
    sendHttpResponse(400, 'blad_sms_aktyw');
}
else {
    require __DIR__ . '/../database/database_ready_functions.php';
    require __DIR__ . '/../msg_office/get_pendig_msgs.php';
    require __DIR__ . '/../msg_phone/send_to_phone.php';
//    require __DIR__ . '/../utils/dictionary.php';
    require __DIR__ . '/../utils/compression.php';

    $truckRegNo = sanitizeText($_POST['sam_nr_rej']);
    if (!$truckRegNo)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $phone = selTruckPhone($truckRegNo);
    if (!$phone)
        sendHttpResponse(400, 'blad_sms_aktyw');

    $language = selPhoneLanguage($phone);
    $dictionary = dajSlownik(false, $language);
    $msg = $dictionary['sms_aktywujacy'] . ' ' . getGlobalVar('url_instalacji_apk');

    updActivSms(time(), $phone);

    sendToPhone($phone, $msg, 'sms');
    sendHttpResponse(200, 'wyslano_sms_aktyw');
}
