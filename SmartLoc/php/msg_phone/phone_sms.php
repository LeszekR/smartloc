<?php

//------------------------------------------------------------------------------
// get msg from sms
// ==> UZUPEŁNIĆ - pobranie wiadomości przysłanych sms-em
/* ==> prowizorka */ $messages = '';

// get the truck id and the driver's name from database
$ROOT = preg_replace('/\\\\php.*/', '', __DIR__) . '\\php\\';
require $ROOT . 'msg_phone\receive_from_phone.php';
require $ROOT . 'database\get_phone_data.php';

$phoneData = getPhoneData($phone);
msgFromPhone($phoneData, $messages, 'sms');
