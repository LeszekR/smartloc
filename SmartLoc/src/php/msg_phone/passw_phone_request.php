<?php

require __DIR__ . '/../msg_phone/passw_phone_make.php';

//------------------------------------------------------------------------------
function phonePasswRequest($phoneData, $message) {

    $phone = $phoneData['telefon'];
    $samochod_id = $phoneData['samochod_id'];

    // clear msg-type indicator (character: 'a')
    $message = substr($message, 1);

    // unpack zip
    $m = unpackMsg(explode('*', $message));
    unpackPosition($m, false, false);
        
    // record firebase id
    updFirebaseId($m[3], $phone);

    // record truck position 
    $idPosition = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
    
    // create the message with new password
    $passwordMsg = phonePasswMsg($phone);

    // the time window for sending new password was not open or it already passed
    if ($passwordMsg === false) {
        sendHttpResponse(408, 'brak_zgody_na_nowe_haslo', false);
    }
    // everything ok - send the password
    else {
        sendToPhone($phone, $passwordMsg, 'sms');
    }

    // make the parent procedure refresh the truck's route duration
    return $idPosition;
}
