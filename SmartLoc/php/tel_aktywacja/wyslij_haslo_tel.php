<?php

//------------------------------------------------------------------------------
if (isset($_GET['telefon']) && !empty($_GET['telefon'])) {

    $phone = sanitizeText($_GET['telefon']);

    require '../0021_wyslij_wiad_telef.php';
    require 'zrob_haslo_tel.php';

    $msg = newPhonePassMsg($phone);

    sendToPhone($phone, $msg, 'sms');
}
