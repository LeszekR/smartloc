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
