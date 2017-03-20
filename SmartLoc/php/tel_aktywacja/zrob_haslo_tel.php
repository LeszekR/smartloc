<?php

require_once '../baza_danych/0000_baza_zapytania_gotowe.php';
require_once 'password_generator.php';

//------------------------------------------------------------------------------
function newPhonePassMsg($phone) {

    // check in DB if the phone is authorised to get new password
    $sendNewPassword = selSendNewPass($phone);
    $msg = '';

    if (!$sendNewPassword) {
        $msg = 'odmowa';
    }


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


        // send the driver the password and the last msg id
        $msg = 'a' . $password . '*' . $lastMsgId;
    }
}
