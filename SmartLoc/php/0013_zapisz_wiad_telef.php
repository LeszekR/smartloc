<?php

// UWAGA 
// - znaki zakazane w treści wiadomości: ^  *    - te znaki są potrzebne do dzielenia treści wiadomości na elementy
// znak ^ oddziela kolejne elementy serii (kolejne pozycje, kolejne wiadomości itd)
// znak * oddziela składniki jednego elementu (np. czas, x, y, treść wiadomości)
// 
//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    require '0021_wyslij_wiad_kier.php';
    require '0011_zapisz_pozycje.php';
    require '0000_baza_zapytania_gotowe.php';


    // unpack zip and fill lacking redundancies
    $unpacked = unpackMsg($_POST['w']);
    $phone = $unpacked[0];
    $messages = $unpacked[1];


    // prepare confirmation of reception of the message(s)
    $recivConfirm = [];
    $recivTime = time();


    BazaPg::Begin();


    // getting truck id and the driver's name from database
    $truckDriver = sqlSelect("public.sl_kierowca", "samochod_id, imie, nazwisko", "telefon = $1", array($phone));

    if ($truckDriver === false) {
        echo logError(" - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu: $t");
        exit(1);
    }
    $samochod_id = $truckDriver['samochod_id'];
    $kierowca = $truckDriver['imie'] . ' ' . $truckDriver['nazwisko'];


    // record pictures if any have been received too
    // 
    // IMPORTANT
    // 
    // 1. only send pics in a message containing a single text-message, otherwise
    // the same pic will show many times as sent with all texts included in multi-text message
    // 
    // 2. only send 1 pic per message, otherwise the office will only ever see the first one
    //    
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


    // record all in database
    foreach ($messages as $msg) {

        $type = $msg[0];
        $m = $msg[1];

        switch ($type) {

            // single position
            case "p":
                recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                break;

            // text message / text and picture message
            case "w":
                $n_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                $o_poz = recordPosition($samochod_id, $recivTime, null, null);
                recordTextMsg($samochod_id, 0, $kierowca, $n_poz, $o_poz, $m[3], $pic);
                array_push($recivConfirm, [$m[0], $recivTime]);
                break;

            // part of divided sms message
            case "s":
                break;

            // position where the telephone received message from the server
            case "q":
                $o_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'o_poz', 'id=$2', array($o_poz, $m[3]));
                break;

            // position where the telephone showed message from the server
            case "y":
                $c_poz = recordPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'c_poz', 'id=$2', array($c_poz, $m[3]));
                break;
        }
    }

    BazaPg::Commit();


    // sending confirmations of reception of the messages just received from the phone
    if (count($recivConfirm)) {
        sendReceivConfirm($phone, $recivConfirm);
    }

    // sending pending messages to which the server has not received reception confs. form the phone
    $pending = getPendingMsgs($phone);
    if ($pending)
        $pending = sendMessagesToDriver($phone, $pending);

    //     // updating the time of last sending of pending msgs. in the database
    //...==> WYKONAĆ PO TESTACH, bo będzie blokowało zrzut na parę minut - zakładam ok 5 min
}
