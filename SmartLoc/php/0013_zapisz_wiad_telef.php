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
    require '0011_zapisz_pozycje.php';
    require '0021_wyslij_wiad_kier.php';


    // ==> WYMIENIĆ na pobieranie telefonu z otwartej sesji
//    session_start();
//    $phone = sanitizeText($_SESSION['phone']);
    /* prowizorka */ $phone = '692704802';


    // prepare confirmation of reception of the message(s)
    $recivConfirm = 'o' . cutTimeString((string) time());


    // get the truck id and the driver's name from database
    $truckDriver = sqlSelect("public.sl_kierowca", "samochod_id, imie, nazwisko", "telefon = $1", array($phone));

    if ($truckDriver === false) {
        echo logError(" - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu: $t");
        exit(1);
    }
    $samochod_id = $truckDriver['samochod_id'];
    $kierowca = $truckDriver['imie'] . ' ' . $truckDriver['nazwisko'];


    // record pictures if any have been received too
    $pix = [];
    $pic = null;
    if (isset($_FILES) && !empty($_FILES)) {
        $regNo = sqlSelect('public.sl_samochod', 'sam_nr_rej', "samochod_id = $samochod_id");

        if ($regNo === false) {
            echo logError(" - zapisywanie zdjęcia od kierowcy - nie znaleziono w bazie samochodu dla samochod_id: $samochod_id");
        }
        else {
            $pix = recordPixHttp($regNo);
        }
    }
    if (count($pix)) {
        $pic = $pix[0];
    }


    // unpack zip and trasnform messages into array
    $messages = unpackMsg($_POST['w']);
    $messages = explode("^", $text);


    // record all in database
    foreach ($messages as $msg) {

        $type = substr($msg, 0, 1);
        $msg = substr($msg, 1);
        $m = explode('*', $msg);

        switch ($type) {

            // position - single or many
            case "p":
                addRecivConfirm($m, $recivConfirm);
                unpackPositions($msg);

                $n = count($m);
                $k = 0;
                while ($k < $n) {
                    recordPosition($samochod_id, $m[0 + $k], $m[1 + $k], $m[2 + $k]);
                    $k += 3;
                }
                break;

            // text message / text and picture message
            case "w":
                addRecivConfirm($m, $recivConfirm);
                unpackPositions($msg);
                $msg[3] = sanitizeText($msg[3]);

                $n_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                $o_poz = recordPosition($samochod_id, $recivTime, null, null);
                recordTextMsg($samochod_id, $msgId, $kierowca, $n_poz, $o_poz, $m[3], $pic);
                break;

            // position where the telephone RECEIVED message from the server
            case "o":
                unpackPositions($msg);
                $o_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'o_poz', 'id=$2', array($o_poz, $m[3]));
                break;

            // position where the telephone SHOWED message from the server
            case "c":
                unpackPositions($msg);
                $c_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'c_poz', 'id=$2', array($c_poz, $m[3]));
                break;

            // part of divided sms message
            case "s":
                break;

            // request for missing parts of divided sms message
            case "b":
                break;
        }
    }


    // send pending messages to which the server has not received reception confs. from the phone
    $pending = getPendingMsgs($phone);
    if ($pending) {
        sendToPhone($phone, prepareMessages($pending), true);
    }

    // send confirmations of reception of the messages
    if (!preg_match('*', $recivConfirm)) {
        pushToPhone($phone, $recivConfirm);
    }


    //     // updating the time of last sending of pending msgs. in the database
    //...==> WYKONAĆ PO TESTACH, bo będzie blokowało zrzut na parę minut - zakładam ok 5 min
}

//------------------------------------------------------------------------------
function addRecivConfirm($m, &$recivConfirm) {
    $recivConfirm .= '*' . (string) $m[0];
    $m = array_splice($m, 1);
}
