<?php

require $ROOT . '0000_kompresja.php';
require $ROOT . 'phone_msg\send_to_phone.php';
require $ROOT . 'phone_msg\passw_phone_make.php';

//------------------------------------------------------------------------------
function phonePasswRequest($phoneData, $messages) {

    $phone = $phoneData['telefon'];
    $samochod_id = $phoneData['samochod_id'];

    // unpack zip
    $m = unpackMsg($messages);

    // record truck position and firebase id
    unpackPosition($m, true);
    recordPosition($samochod_id, $m[0], $m[1], $m[2]);

    $firebaseId = $m[3];
    insFirebaseId($firebaseId, $phone);

    
    // create the message with new password
    $msg = phonePasswMsg($phone);

    
    // the time window for sending new password was not open or it already passed
    if ($msg === false) {
        require $ROOT . 'utils\send_http_response.php';
        sendHttpResponse(401, 'brak_sms_aktyw',false);
    }
    
    // everything ok - send the password
    else {
        sendToPhone($phone, $msg, 'sms');
    }
    
    
    // make the parent procedure refresh the truck's route duration
    return true;
}
