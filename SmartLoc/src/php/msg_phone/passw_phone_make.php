<?php

//require $ROOT . './src/php/database/database_ready_functions.php';
require $ROOT . './src/php/utils/password_generator.php';

//------------------------------------------------------------------------------
function phonePasswMsg($phone) {

    // check in DB if the phone is authorised to get new password
    $activSmsTime = selActivSmsTime($phone);
    $maxTime = getGlobalVar('czas_na_nowe_haslo');


    // the time window for sending new password was not open or it already passed
    if ($activSmsTime === null || $activSmsTime + $maxTime < time()) {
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
        updPhonePassword($hash, $phone);


        // get the id of the last msg received from this phone
        $lastMsgId = selLastMsgId($phone);

        if ($lastMsgId == null) {
            $lastMsgId = 0;
        }


        // send the driver the password and the last msg id
        $msg = 'a' . $password . '*' . $lastMsgId;
    }

    return $msg;
}
