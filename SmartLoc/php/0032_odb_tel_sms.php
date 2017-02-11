<?php

//------------------------------------------------------------------------------
// get msg from sms
// ==> UZUPEŁNIĆ - pobranie wiadomości przysłanych sms-em
/* prowizorka */ $messages = '';

require '0013_wiad_telef.php';
receiveMsgFromPhone($phone, $messages, 'sms');
