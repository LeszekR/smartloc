<?php

//------------------------------------------------------------------------------
function &getPendingMsgsSms($phone, $smsOnly) {

    $sendAll = [];

    $pendingMsgs = selPendingMsgs($phone, $smsOnly);
    if ($pendingMsgs)
        array_push($sendAll, preparePendingMsgs($pendingMsgs));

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

    // ==> UZUPEŁNIĆ: pobranie z bazy brakujących części sms-ów
    return false;
}

//------------------------------------------------------------------------------
function &prepareSms($msg) {
    // ==> UZUPEŁNIĆ: podzielić wiadomość na mniejsze jeśli jest za duża na 1 sms
    // zapisać wszystkie części w db
    // wysłać je po kolei smsami
    
    $smsArr = [];
    /* prowizorka */ array_push($smsArr, $msg);

    return $smsArr;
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


