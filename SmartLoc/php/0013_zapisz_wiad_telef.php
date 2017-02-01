<?php

// UWAGA 
// - znaki zakazane w treści wiadomości: ^  *    - te znaki są potrzebne do dzielenia treści wiadomości na elementy
// znak ^ oddziela kolejne elementy serii (kolejne pozycje, kolejne wiadomości itd)
// znak * oddziela składniki jednego elementu (np. czas, x, y, treść wiadomości)
// 
// IMPORTANT
// 
// 1. only send pics in a message containing a single text-message, otherwise
// the same pic will show many times as sent with all texts included in multi-text message
// 
// 2. only send 1 pic per message, otherwise the office will only ever see the first one
//    
//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    require '0000_baza_zapytania_gotowe.php';
    require '0000_daj_wiad_do_wyslania.php';
    require '0000_kompresja.php';
    require '0011_zapisz_pozycje.php';
    require '0021_wyslij_wiad_telef.php';



    // ==> WYMIENIĆ na pobieranie telefonu z otwartej sesji
//    session_start();
//    $phone = sanitizeText($_SESSION['phone']);
//    /* prowizorka */ $phone = '692704802';
    /* prowizorka */ $phone = '607572007';


//    receiveMsgFromPhone($phone);
//}
//
////------------------------------------------------------------------------------
//function receiveMsgFromPhone($phone) {

    // get the truck id and the driver's name from database
    $truckDriver = selTruckDriver($phone);

    if ($truckDriver === false) {
        echo logError(' - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu:' . $t);
        exit(1);
    }
    $samochod_id = $truckDriver['samochod_id'];
    $kierowca = $truckDriver['imie'] . ' ' . $truckDriver['nazwisko'];


    // record pictures if any have been received too
    $pix = [];
    $pic = null;
    if (isset($_FILES) && !empty($_FILES)) {

        $regNo = selRegNo($samochod_id);

        if ($regNo === false) {
            echo logError(' - zapisywanie zdjęcia od kierowcy - '
                    . 'nie znaleziono w bazie samochodu dla samochod_id: ' . $samochod_id);
        }
        else {
            require '0014_zapisz_zdjecia.php';

            $orderNo = selOrderNo($regNo);
            if ($orderNo) {
                $pix = recordPixHttp($orderNo);
            }
            else {
                $pix = recordPixHttp($regNo);
            }
        }
    }
    if (count($pix)) {
        $pic = $pix[0];
    }


    // unpack zip and trasnform messages into array
    $messages = unpackMsg($_POST['w']);
    $messages = explode("^", $messages);


    // prepare confirmation of reception of the message(s)
    $recivTime = cutTimeString((string) time());
    $o_pos = null;
    $recivConfirm = [];
    array_push($recivConfirm, [$recivTime, '']);


    // record all in database
    foreach ($messages as $msg) {

        $type = substr($msg, 0, 1);
        $msg = substr($msg, 1);
        $m = explode('*', $msg);

        switch ($type) {

            // position - single or many
            case "p":
                unpackPosition($m, true);
                $msgId = addRecivConfirm($m, $samochod_id, $recivConfirm, $type);

                if ($msgId !== false) {

                    $nAttempts = count($m);
                    $k = 1;
                    $n_poz;
                    while ($k < $nAttempts) {
                        $n_poz = recordPosition($samochod_id, $m[0 + $k], $m[1 + $k], $m[2 + $k]);
                        $k += 3;
                    }

                    // record reception time of this series of positions
                    if ($nAttempts > 4) {
                        if ($o_pos === null)
                            $o_poz = recordPosition($samochod_id, $recivTime, null, null);
                        recordTextMsg($samochod_id, $msgId, $kierowca, $n_poz, $o_poz, 'gps (' . (int) ($nAttempts / 3) . ')', $pic);
                    }
                }
                break;


            // text message / text and picture message
            case "w":
                unpackPosition($m);
                $msgId = addRecivConfirm($m, $samochod_id, $recivConfirm, $type);

                if ($msgId) {

                    $msg[4] = sanitizeText($m[4]);

                    $n_poz = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
                    if ($o_pos === null)
                        $o_poz = recordPosition($samochod_id, $recivTime, null, null);
                    recordTextMsg($samochod_id, $msgId, $kierowca, $n_poz, $o_poz, $m[4], $pic);
                }

                break;


            // position where the telephone RECEIVED message from the server
            case "o":
                unpackPosition($m);
                $position = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
                for ($i = 4; $i < count($m); $i++) {
                    insMsgPosition('o_poz', $position, (int) $m[$i]);
                }
                break;


            // position where the telephone SHOWED message from the server
            case "c":
                unpackPosition($m);
                $position = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
                for ($i = 4; $i < count($m); $i++) {
                    insMsgPosition('c_poz', $position, (int) $m[$i]);
                }
                break;


            // part of divided sms message
            case "s":
                break;


            // request for missing parts of divided sms message
            case "b":
                break;
        }
    }


    // prepare confirmations of reception of the messages
    $sendAll = [];

    $recivConfirmStr = '';
    foreach ($recivConfirm as $rconf) {
        if (strpos($rconf[1], '*') !== false) {
            $recivConfirmStr .= '^o' . $rconf[0] . $rconf[1];
        }
    }
    if ($recivConfirmStr !== '') {
        array_push($sendAll, substr($recivConfirmStr, 1));
    }


    // check if it is time to send pending msgs or ask for sms gaps
    $isTimeForPending = isTimeForPending($phone);


    // prepare 
    // - pending messages to which the server has not received reception confs. from the phone
    // - gaps in sms waiting for being filled
    $pendingMsgs = '';
    if ($isTimeForPending === 't') {

        $pendingMsgs = selPendingMsgs($phone);
        if ($pendingMsgs)
            array_push($sendAll, preparePendingMsgs($pendingMsgs));

        $smsGaps = selSmsGaps($phone);
        if ($smsGaps)
            array_push($sendAll, prepareSmsGaps($smsGaps));

        // updating the time of last sending of pending msgs. in the database
        if (count($sendAll))
            updPendingTime($phone);
    }

    // send
    // - reception confirmations
    // - pending messages
    // - request for lacking parts of sms msgs. (sms gaps)
    if (count($sendAll)) {
        
        $nAttempts = getGlobalVar('n_prob_wyslania_siec');
        
        $sendAllString = '';
        foreach ($sendAll as $str)
            $sendAllString .= '^' . $str;
        
        sendToPhone($phone, substr($sendAllString, 1), 'http', $nAttempts);
    }
}

//------------------------------------------------------------------------------
function addRecivConfirm(&$m, $samochod_id, &$recivConfirm, $type) {

    // do not confirm reception of a single position
    if ($type === 'p' && count($m) === 4)
        return true;

    // msg id
    $msgId = (string) $m[0];


    // check if the message has already been received
    $msgRecivTime = selMsgRecivTime($msgId, $samochod_id);


    // add message reception confirmation
    if ($msgRecivTime === false) {
        $recivConfirm[0][1] .= '*' . $msgId;
        return $msgId;
    }
    else {
        $n = count($recivConfirm);

        for ($i = 0; $i < $n; $i++) {
            if ($recivConfirm[$i][0] === $msgRecivTime) {
                $recivConfirm[$i][1] .= '*' . $msgId;
                break;
            }
        }

        if ($i === $n) {
            array_push($recivConfirm, [$msgRecivTime, '*' . $msgId]);
        }
        return false;
    }
}
