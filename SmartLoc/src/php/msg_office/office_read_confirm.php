<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/database/database_ready_functions.php';
require $ROOT . './src/php/utils/compression.php';
require $ROOT . './src/php/msg_office/get_pendig_msgs.php';
require $ROOT . './src/php/msg_phone/send_to_phone.php';

//------------------------------------------------------------------------------
if (isset($_POST['id']) && !empty($_POST['id'])) {

    $msgId = sanitizeText($_POST['id']);
    
    recivOfficeReadCofirm($msgId);
}

//------------------------------------------------------------------------------
function recivOfficeReadCofirm($msgId) {
    $time = time();

    BazaPg::Begin();

    $msgData = selMsgDataId($msgId);
    $samochod_id = $msgData['samochod_id'];

    $c_poz = insOfficeMsgTime($samochod_id, $time);

    updMsgPositionC($c_poz, $msgId);

    BazaPg::Commit();


    $od_kierowcy = $msgData['od_kierowcy'];
    $phone = selPhone($samochod_id);
    
    $msg = prepareReadConfMsg($time, $msgId);

    sendToPhone($phone, $msg, 'push');
}
