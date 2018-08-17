<?php

//------------------------------------------------------------------------------
// get msg from sms
// ==> UZUPEŁNIĆ - pobranie wiadomości przysłanych sms-em
/* ==> prowizorka */ $messages = '';
/* ==> prowizorka */ $phone = '';

// get the truck id and the driver's name from database
$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/msg_phone/receive_from_phone.php';
require $ROOT . './src/php/database/get_phone_data.php';

$phoneData = getPhoneData($phone);
msgFromPhone($phoneData, $messages, 'sms');
