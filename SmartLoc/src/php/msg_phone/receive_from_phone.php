<?php

// UWAGA 
// - znaki zakazane w treści wiadomości: ^  *    - te znaki są potrzebne do dzielenia treści wiadomości na elementy
// znak ^ oddziela kolejne elementy serii (kolejne pozycje, kolejne wiadomości itd)
// znak * oddziela składniki jednego elementu (np. czas, x, y, treść wiadomości)
// 
// IMPORTANT
// 
// 1. only send pics from the phone in a message containing a single text-message, otherwise
// the same pic will show many times as if sent with all texts included in multi-text message
// 
// 2. only send 1 pic per message, otherwise the office will only ever see the first one
//    
//------------------------------------------------------------------------------
function msgFromPhone($phoneData, $messages, $replyMethod, $pic = '') {

    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require __DIR__ . '/../msg_office/get_pendig_msgs.php';
    $logId = 'msgFromPhone()';

    // prepare confirmation of reception of the message(s)
    $recivTime = cutTimeString((string) time());
    $o_pos = null;
    $recivConfirm = [];
    $deliveredMsgsIds = [];
    array_push($recivConfirm, [$recivTime, '']);
    $newPosition = false;


    // retrieve truck data
    $phone = $phoneData['telefon'];
    $samochod_id = $phoneData['samochod_id'];
    $kierowca = $phoneData['imie'] . ' ' . $phoneData['nazwisko'];


    // unpack zip and trasnform messages into array
    $messages = unpackMsg($messages);
    $messages = explode("^", $messages);


    // record all in database
    foreach ($messages as $msg) {

        $type = substr($msg, 0, 1);
        $msg = substr($msg, 1);
        $m = explode('*', $msg);

        switch ($type) {

            // position - single or many
            case "p":
                $newPosition = true;
                unpackPosition($m, true, false);

//                logDebug($logId . ' phone: ' . $phone . ', positions: ' . implode(' | ', $m));
//                 TODO ==> USUNĄĆ po ostatecznym zatwierdzeniu, że wiadomości z pozycjami nie mają id
//                $msgId = addRecivConfirm($m, $samochod_id, $recivConfirm, $type);
//                if ($msgId !== false) {

                $n = count($m);
//                 TODO ==> USUNĄĆ po ostatecznym zatwierdzeniu, że wiadomości z pozycjami nie mają id
//                $k = 1;
                $k = 0;
                $n_poz;
                while ($k + 2 < $n) {
                    $n_poz = recordPosition($samochod_id, $m[0 + $k], $m[1 + $k], $m[2 + $k]);
                    $k += 3;
                }
                // TODO ==> USUNĄĆ po ostatecznym zatwierdzeniu, że wiadomości z pozycjami nie mają id
//                // record reception time of this series of positions
//                if ($n > 4) {
//                    if ($o_pos === null)
//                        $o_poz = recordPosition($samochod_id, $recivTime, null, null);
//                    insIdPhoneMsg($samochod_id, $msgId, $kierowca, $n_poz, $o_poz, 'gps (' . (int) ($n / 3) . ')', $pic);
//                    }
//                }
                break;


            // text message / text and picture message
            case "w":
                $newPosition = true;
                unpackPosition($m, false, true);
                $msgId = addRecivConfirm($m, $samochod_id, $recivConfirm, $type);

                if ($msgId) {

                    $msg[4] = sanitizeText($m[4]);

                    $n_poz = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
                    if ($o_pos === null)
                        $o_poz = recordPosition($samochod_id, $recivTime, null, null);
                    insIdPhoneMsg($samochod_id, $phone, $msgId, $kierowca, $n_poz, $o_poz, $m[4], $pic);
                }
                break;


            // position where the telephone RECEIVED message from the server
            case "o":
                $newPosition = false;
                unpackPosition($m, false, false);
                $posId = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                // ==> USUNĄĆ po ostatecznym zatwierdzeniu, że wiadomości z pozycjami nie mają id
//                $posId = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
//                for ($i = 4; $i < count($m); $i++) {
                for ($i = 3; $i < count($m); $i++) {
                    updMsgPositionO($posId, (int) $m[$i]);
                    array_push($deliveredMsgsIds, (int) $m[$i]);
                }
                break;


            // position where the telephone SHOWED message from the server
            case "c":
                $newPosition = true;
                unpackPosition($m, false, false);
                $posId = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                // TODO ==> USUNĄĆ po ostatecznym zatwierdzeniu, że wiadomości z pozycjami nie mają id
//                $posId = recordPosition($samochod_id, $m[1], $m[2], $m[3]);
//                for ($i = 4; $i < count($m); $i++) {
                for ($i = 3; $i < count($m); $i++) {
                    updMsgPositionC($posId, (int) $m[$i]);
                    array_push($deliveredMsgsIds, (int) $m[$i]);
                }
                break;


            // part of divided sms message
            case "s":
                // $newPosition = ...; TODO ==> UZUPEŁNIć: nowa pozycja lub nie, zależnie od treści tej cz. sms
                // TODO ==> UZUPEŁNIĆ: zapisywanie części sms
                break;


            // request for missing parts of divided sms message
            case "b":
                // TODO ==> UZUPEŁNIĆ: odpowiedź na żądanie dosłania części sms
                break;


            // EventReport 
            case "e":
                // TODO ==> UZUPEŁNIĆ: zapisać w db, pokazać w UI
                break;
        }
    }


    $sendAll = [];

    // *** get pending-msgs + sms-gaps + pix - all
    if ($replyMethod === 'http') {
        $sendAll = getPendingMsgsSms($phone);
    }

    // prepare confirmations of reception of the messages
    $recivConfirmStr = '';
    foreach ($recivConfirm as $rconf) {
        if (strpos($rconf[1], '*') !== false) {
            $recivConfirmStr .= '^o' . $rconf[0] . $rconf[1];
        }
    }
    if ($recivConfirmStr !== '') {
        array_push($sendAll, substr($recivConfirmStr, 1));
    }

    // send:
    // - pending messages
    // - request for sms-gaps (missing parts of sms msgs.)
    // - reception confirmations
    prepareSendToPhone($phone, $sendAll, $replyMethod);


    // clear sms-texts from db where all parts of sms have been delivered
    if (count($deliveredMsgsIds)) {
        clearReceivedSms($deliveredMsgsIds);
    }

    return $newPosition;
}

//------------------------------------------------------------------------------
function addRecivConfirm(&$msg, $samochod_id, &$recivConfirm, $type) {

    // do not confirm reception of a single position
    if ($type === 'p' && count($msg) === 4) {
        return true;
    }

    // msg id
    $msgId = (string) $msg[0];


    // check if the message has already been received
    $msgRecivTime = selMsgRecivTime($msgId, $samochod_id);


    // add message reception confirmation
    if ($msgRecivTime === false) {
        $recivConfirm[0][1] .= '*' . $msgId;

        // the message has not been recorded yet - it will be recorded with this id:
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

        // this message has already been recorded in db - it will not be recorded again
        return false;
    }
}

//------------------------------------------------------------------------------
function clearReceivedSms($receivedMsgsIds) {
    // TODO ==> UZUPEŁNIĆ: sprawdzić czy wypełniły się luki w odbiorze jakichś sms
    // i usunąć z bazy danych wszystkie sms, które zostały w całości potwierdzone
}

//------------------------------------------------------------------------------
function recordPosition($samochod_id, $c, $x, $y) {

    // Baza danych sprawdza sama czy taka pozycja jest już zapisana 
    // database/functions: smartloc.zapisz_pozycje(...) will not record same position twice in database.

    if ($x == '') {
        $x = null;
    }
    if ($y == '') {
        $y = null;
    }
    if ($x < -10 && $x > -20 || $y > 60 && $y < 80) {
        $x = null;
        $y = null;
    }

    return insIdPosition($samochod_id, $c, $x, $y);
}
