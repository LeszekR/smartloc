<?php

//------------------------------------------------------------------------------
function preparePendingMsgs($messagesArr) {
    $msgReady = '';
    foreach ($messagesArr as $msg) {
        $msgReady .= '^' . prepareMsg($msg['id'], $msg['czas_nad'], $msg['nadawca'], $msg['tresc']);
    }
    return substr($msgReady, 1);
}

//------------------------------------------------------------------------------
function prepareSmsGaps($smsGaps) {

    // ==> UZUPEŁNIĆ dla obsłużenia wiadomości dzielonych dla sms-ów
    return false;
}

//------------------------------------------------------------------------------
function prepareMsg($id, $sendTime = null, $author = null, $text = null) {

    if ($text === null) {
        $msgData = selMsgData($sql, $id);
        $author = $msgData['nadawca'];
        $sendTime = cutTimeString($msgData['czas_nad']);
        $text = $msgData['tresc'];
    }

    return 'w' . $id . '*' . $sendTime . '*' . $author . '*' . $text;
}

//------------------------------------------------------------------------------
function cutTimeString($time) {
// ==> POPRAWIĆ - odkomentowac usuwanie ostatnich 2 cyfr
//    return substr($time, 0, strlen($time) - 2);
    return $time;
}

//------------------------------------------------------------------------------
function preparePendingMsgsSms($phone, $sendMethod, &$sendAll = null) {

    if ($sendAll === null)
        $sendAll = [];

    $pendingMsgs = selPendingMsgs($phone);
    if ($pendingMsgs)
        array_push($sendAll, preparePendingMsgs($pendingMsgs));

    $smsGaps = selSmsGaps($phone);
    if ($smsGaps)
        array_push($sendAll, prepareSmsGaps($smsGaps));


    $sendAllString = '';
    if (count($sendAll)) {
        
        if ($sendMethod !== 'sms') {
            // ==> UZUPEŁNIĆ - zapisać w kierowca_monitorowany.pending_msgs_sms 
            // identyfikatory wysyłanych wiadomości i części sms - jako string odddzielony przecinkami
        }
        
        foreach ($sendAll as $str)
            $sendAllString .= '^' . $str;

        $sendAllString = substr($sendAllString, 1);
    }

    return $sendAllString;
}
