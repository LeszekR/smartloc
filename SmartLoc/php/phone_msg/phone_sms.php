<?php

//------------------------------------------------------------------------------
// get msg from sms
// ==> UZUPEŁNIĆ - pobranie wiadomości przysłanych sms-em
/* ==> prowizorka */ $messages = '';

// get the truck id and the driver's name from database
require $ROOT . 'phone_msg/receive_from_phone.php';
require $ROOT . '0030_daj_samoch_tel.php';

$phoneData = getPhoneData($phone);
msgFromPhone($phoneData, $messages, 'sms');
