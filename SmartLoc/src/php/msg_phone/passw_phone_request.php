<?php

require $ROOT . './src/php/msg_phone/passw_phone_make.php';

//------------------------------------------------------------------------------
function phonePasswRequest($phoneData, $message) {

    $phone = $phoneData['telefon'];
    $samochod_id = $phoneData['samochod_id'];


    // clear msg-type indicator (character: 'a')
    $message = substr($message, 1);


    // unpack zip
    $m = unpackMsg(explode('*', $message));
    unpackPosition($m, false, false);
    
    
    // record truck position 
    recordPosition($samochod_id, $m[0], $m[1], $m[2]);

    
    // record firebase id
    updFirebaseId($m[3], $phone);


    // create the message with new password
    $msg = phonePasswMsg($phone);


    // the time window for sending new password was not open or it already passed
    if ($msg === false) {
        sendHttpResponse(408, 'brak_zgody_na_nowe_haslo', false);
    }

    // everything ok - send the password
    else {
        sendToPhone($phone, $msg, 'sms');
    }


    // make the parent procedure refresh the truck's route duration
    return true;
}
