<?php

//------------------------------------------------------------------------------
function &getPendingMsgsSms($phone, $smsOnly) {

    $sendAll = [];

    $pendingMsgs = selPendingMsgs($phone, $smsOnly);
    if ($pendingMsgs) {
        array_push($sendAll, preparePendingMsgs($pendingMsgs));

        // ==> UZUPEŁNIĆ: pobranie / przygotowanie zdjęć do wysłania przez http lub push
        // wykorzystać do http 0004_daj_zdjecie.php
    }

    $smsGaps = selSmsGaps($phone, $smsOnly);
    if ($smsGaps)
        array_push($sendAll, prepareSmsGaps($smsGaps));

    return $sendAll;
}

//------------------------------------------------------------------------------
function preparePendingMsgs($messagesArr) {
    $msgReady = '';
    foreach ($messagesArr as $msg) {
        $msgReady .= '^' . prepareMsg($msg['id'], $msg['czas_nad'], $msg['nadawca'], $msg['tresc'], $msg['zdjecie']);
    }
    return substr($msgReady, 1);
}

//------------------------------------------------------------------------------
function prepareSmsGaps($smsGaps) {

    // ==> UZUPEŁNIĆ dla obsłużenia wiadomości dzielonych dla sms-ów
    return false;
}

//------------------------------------------------------------------------------
function prepareMsg($id, $sendTime=null, $author = null, $msg = null, $pic = null) {

    if ($sendTime !== null) {
        $msgData = selMsgData($id);
        
        $sendTime = cutTimeString($msgData['czas_nad']);
        $author = $msgData['nadawca'];
        $msg = $msgData['tresc'];
        $pic = $msgData['zdjecie'];
    }
    
    if ($pic !== null && $pic !== '')
        $pic = '*' . $pic;

    return 'w' . $id . '*' . $sendTime . '*' . $author . '*' . $msg . $picAddr;
}

//------------------------------------------------------------------------------
function cutTimeString($time) {
// ==> POPRAWIĆ - odkomentowac usuwanie ostatnich 2 cyfr
//    return substr($time, 0, strlen($time) - 2);
    return $time;
}


