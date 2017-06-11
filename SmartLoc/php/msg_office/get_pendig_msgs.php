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

//------------------------------------------------------------------------------
function prepareTransportOrder($ordNo) {
    
    $ordData = selTrpOrderData($ordNo);
    $addrData = selTrpAddrData($ordNo);
    $ferryData = selTrpFerryData($ordNo);


    // basic data
    $order = $ordData['nr_zlec_naszego'] . '*'
            . $ordData['typ_nacz'] . '*'
            . $ordData['ladunek'] . '*'
            . $ordData['nr_referencyjny'] . '*'
            . $ordData['uwagi_spec'];


    // addresses
    $addrLoad = '';
    $addrUnload = '';
    $addrCustBord = '';
    $addrCustFinal = '';

    $nLoad = 0;
    $nUnload = 0;
    $nCustBord = 0;
    $nCustFinal = 0;

    foreach ($addrData as $a) {
        switch ($a['zal_rozl']) {
            case 'zaladunek':
                $nLoad ++;
                addAddress($addrLoad, $a);
                break;
            case 'rozladunek':
                $nUnload ++;
                addAddress($addrUnload, $a);
                break;
            case 'odprawa_granica':
                $nCustBord ++;
                addAddress($addrCustBord, $a);
                break;
            case 'odprawa_ostateczna':
                $nCustFinal ++;
                addAddress($addrCustFinal, $a);
                break;
        }
    }

    $addrLoad = '*' . $nLoad . $addrLoad;
    $addrUnload = '*' . $nUnload . $addrUnload;

    if ($nCustBord) {
        $addrCustBord = '*' . $nCustBord . $addrCustBord;
    }
    if ($addrCustBord == '') {
        $addrCustBord = '*0';
    }

    if ($nCustFinal) {
        $addrCustFinal = '*' . $nCustFinal . $addrCustFinal;
    }
    if ($addrCustFinal == '') {
        $addrCustFinal = '*0';
    }


    // ferries
    $ferry = '';
    if ($ferryData) {

        $ferry = '*' . strval(count($ferryData));

        foreach ($ferryData as $f) {
            $ferry .= '*' .
                    $f['port_wyplyniecia'] . '*' .
                    $f['port_docelowy'] . '*' . 
                    $f['armator'] . '*' .
                    $f['data_godz_wypl'];
        }
    }
    if ($ferryData == '') {
        $ferryData = '*0';
    }


    // full string with transport order
    return    $order
            . $addrLoad
            . $addrUnload
            . $ferry
            . $addrCustBord
            . $addrCustFinal;
}

//------------------------------------------------------------------------------
function addAddress(&$string, $address) {
    $string .= '*' .
            $address['przew_start'] . '*' .
            $address['przew_end'] . '*' .
            $address['nazwa_firmy'] . '*' .
            $address['miasto'] . '*' .
            $address['kod'] . '*' .
            $address['kod_2'] . '*' .
            $address['ulica'] . '*' .
            $address['nr_domu'] . '*' .
            $address['nr_lokalu'] . '*' .
            $address['x'] . '*' .
            $address['y'];
}
