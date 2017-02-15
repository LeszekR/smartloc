<?php

//------------------------------------------------------------------------------
function &getPendingMsgsSms($phone, $cronWaitWithSms = null) {

    $msgArr = [];


    // get pending-msgs and sms-gaps
    $pendingMsgs = selPendingMsgs($phone, $cronWaitWithSms);
    if ($pendingMsgs) {
        array_push($msgArr, preparePendingMsgs($pendingMsgs));
    }

    $smsGaps = selSmsGaps($phone, $cronWaitWithSms);
    if ($smsGaps) {
        array_push($msgArr, prepareSmsGaps($smsGaps));
    }

    // sms : return msgs to be sent via sms + their ids to be marked "sent_via_sms"
    if ($cronWaitWithSms !== null) {


        // if $cronWaitWithSms !== null then preparePendingSms returns 
        $wait = false;
        $msgIdArr = [];

        if ($pendingMsgs) {
            foreach ($pendingMsgs as $pm) {
                if ($pm['wyslij'] === 't') {
                    array_push($msgIdArr, $pm['id']);
                }
                else {
                    $wait = true;
                }
            }
        }
        /*==> prowizorka do testów*/ $wait = true;
        $pendingMsgSms = ['msgsAndSms' => $msgArr, 'msgIds' => $msgIdArr, 'wait' => $wait];
        return $pendingMsgSms;
    }

    // http : return only msgs if they are to be sent via http
    else
        return $msgArr;
}

//------------------------------------------------------------------------------
function preparePendingMsgs($messagesArr) {
    $msgReady = '';
    foreach ($messagesArr as $msg) {
        if ($msg['wyslij'])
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
    /* ==> prowizorka */ array_push($smsArr, $msg);

    return $smsArr;
}

//------------------------------------------------------------------------------
function prepareMsg($id, $sendTime = null, $author = null, $msg = null, $pic = '') {

    if ($sendTime === null) {
        $msgData = selMsgData($id);

        $sendTime = cutTimeString($msgData['czas_nad']);
        $author = $msgData['nadawca'];
        $msg = $msgData['tresc'];
        $pic = $msgData['zdjecie'];
    }

    if ($pic !== null)
        $pic = '*' . $pic;

    return 'w' . $id . '*' . $sendTime . '*' . $author . '*' . $msg . $pic;
}

//------------------------------------------------------------------------------
function cutTimeString($time) {
// ==> POPRAWIĆ - odkomentowac usuwanie ostatnich 2 cyfr
//    return substr($time, 0, strlen($time) - 2);
    return $time;
}

//------------------------------------------------------------------------------
function prepareSendToPhone($phone, $sendAll, $replyMethod) {

    if (count($sendAll)) {

        $sendAllString = '';
        foreach ($sendAll as $str)
            $sendAllString .= '^' . $str;

        sendToPhone($phone, substr($sendAllString, 1), $replyMethod);
    }
}
