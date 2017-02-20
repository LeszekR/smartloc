<?php

//------------------------------------------------------------------------------
function getPendingMsgsSms($phone, $time = null) {

    $msgArr = [];


    // get pending-msgs and sms-gaps
    $pendingMsgs = selPendingMsgs($phone, $time);
    if ($pendingMsgs) {
        array_push($msgArr, preparePendingMsgs($pendingMsgs, $time));
    }

    $smsGaps = selSmsGaps($phone, $time);
    if ($smsGaps) {
        array_push($msgArr, prepareSmsGaps($smsGaps, $time));
    }

    // sms : return msgs to be sent via sms + their ids to be marked "sent_via_sms"
        if ($time !== null) {

        $wait = false;
        $msgIdArr = [];

        if ($pendingMsgs) {
            foreach ($pendingMsgs as $pm) {
                if ($pm['czekaj'] === 't') {
                    $wait = true;
                }
                else {
                    array_push($msgIdArr, $pm['id']);
                }
            }
        }
        $pendingMsgSms = ['msgsAndSms' => $msgArr, 'msgIds' => $msgIdArr, 'wait' => $wait];
        return $pendingMsgSms;
    }

    // http : return only msgs if they are to be sent via http
    else
        return $msgArr;
}

//------------------------------------------------------------------------------
function preparePendingMsgs($messagesArr, $time = null) {
    $msgReady = '';
    if ($time === null)
        foreach ($messagesArr as $msg)
            $msgReady .= '^' . prepareMsg($msg['id'], $msg['czas_nad'], $msg['nadawca'], $msg['tresc'], $msg['zdjecie']);
    else
        foreach ($messagesArr as $msg) {
            if ($msg['czekaj'] === 'f')
                $msgReady .= '^' . prepareMsg($msg['id'], $msg['czas_nad'], $msg['nadawca'], $msg['tresc'], $msg['zdjecie']);
        }
    return substr($msgReady, 1);
}

//------------------------------------------------------------------------------
function prepareSmsGaps($smsGaps, $time = null) {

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
function prepareReadConfMsg($time, $msgId) {
    $time = cutTimeString($time);
    return 'c' . $time . '*' . $msgId;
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
