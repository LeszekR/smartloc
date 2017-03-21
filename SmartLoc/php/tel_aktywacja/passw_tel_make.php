<?php

require_once '../baza_danych/0000_baza_zapytania_gotowe.php';
require_once 'utils/password_generator.php';

//------------------------------------------------------------------------------
function phonePasswMsg($phone) {

    // check in DB if the phone is authorised to get new password
    $activSmsTime = selActivSmsTime($phone);
    $maxTime = getGlobalVar('czas_na_nowe_haslo');

    
    // the time window for sending new password was not open or it already passed
    if ($activSmsTime === null || $activSmsTime + $maxTime < now()) {
        $msg = false;
    }
    
    // time window OK
    else {

        $password = generateUserPassword();


        // hash new password and record it in DB
        $options = [
            'cost' => 9,
            'salt' => mcrypt_create_iv(22, MCRYPT_DEV_URANDOM)
        ];
        $hash = password_hash($password, PASSWORD_BCRYPT, $options);
        $time = time();
        updPhonePassword($hash, $time, $phone);


        // get the id of the last msg received from this phone
        $lastMsgId = selLastMsgId($phone);


        // send the driver the password and the last msg id
        $msg = 'a' . $password . '*' . $lastMsgId;
    }

    return $msg;
}
