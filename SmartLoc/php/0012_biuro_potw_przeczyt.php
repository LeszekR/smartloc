<?php

require './baza_danych/0000_baza_zapytania_gotowe.php';
require '0000_kompresja.php';
require '0000_daj_wiad_do_wyslania.php';
require '0021_wyslij_wiad_telef.php';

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

    $c_poz = insMsgOfficeReadTime($samochod_id, $time);

    updMsgPositionC($c_poz, $msgId);

    BazaPg::Commit();


    $od_kierowcy = $msgData['od_kierowcy'];
    $phone = selPhone($samochod_id);
    
    $msg = prepareReadConfMsg($time, $msgId);

    sendToPhone($phone, $msg, 'push');
}
