<?php

//require $ROOT . '/php/utils/compression.php';
//require $ROOT . '/php/msg_phone/send_to_phone.php';
require $ROOT . '/php/msg_phone/passw_phone_make.php';

//------------------------------------------------------------------------------
function phonePasswRequest($phoneData, $messages) {

    $phone = $phoneData['telefon'];
    $samochod_id = $phoneData['samochod_id'];

    // unpack zip
    $m = unpackMsg(explode('*', $messages));

    // record truck position and firebase id
    unpackPosition($m, true);
    recordPosition($samochod_id, $m[0], $m[1], $m[2]);
    updFirebaseId($m[3], $phone);

    
    // create the message with new password
    $msg = phonePasswMsg($phone);

    
    // the time window for sending new password was not open or it already passed
    if ($msg === false) {
//        require $ROOT . '/php/utils/send_http_response.php';
        sendHttpResponse(401, 'blad_sms_aktyw',false);
    }
    
    // everything ok - send the password
    else {
        sendToPhone($phone, $msg, 'sms');
    }
    
    
    // make the parent procedure refresh the truck's route duration
    return true;
}
