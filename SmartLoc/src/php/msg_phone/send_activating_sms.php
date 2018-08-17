<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/utils/send_http_response.php';


//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (!isset($_POST['sam_nr_rej']) || empty($_POST['sam_nr_rej'])) {
    sendHttpResponse(400, 'blad_sms_aktyw');
}
else {
    require $ROOT . './src/php/database/database_ready_functions.php';
    require $ROOT . './src/php/utils/dictionary.php';
    require $ROOT . './src/php/utils/compression.php';
    require $ROOT . './src/php/msg_office/get_pendig_msgs.php';
    require $ROOT . './src/php/msg_phone/send_to_phone.php';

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
