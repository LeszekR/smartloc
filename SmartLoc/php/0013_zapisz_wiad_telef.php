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

    // safety - clean text from dangerous chars
    $w = sanitizeText($_POST['w']);

    // unpack zip and fill lacking redundancies
    $unpacked = unpackMsg($w);
    $phone = $unpacked[0];
    $messages = $unpacked[1];


    // record pictures if some have been received too
    // 
    // IMPORTANT
    // 
    // 1. only send pics in a message containing a single text-message, otherwise
    // the same pic will show many times as sent with all texts included in multi-text message
    // 
    // 2. only send 1 pic per message, otherwise the office will ever see only the first one
    
    $pix = [];
    $pic = 'null';
    if (isset($_FILES) && !empty($_FILES)) {
        $pix = recDbPixHttp($sam[0]);
    }
    if (count($pix)) {
        $pic = $pix[0];
    }


    // prepare confirmation of reception of the message
    $recivConfirm = [];
    $recivTime = time();


    BazaPg::Begin();

    // getting truck id and the driver's name from database
    $truckDriver = sqlSelect("public.sl_kierowca", "samochod_id, imie, nazwisko", "telefon = $1", array($t));
    $samochod_id = $truckDriver['samochod_id'];
    $kierowca = $truckDriver['imie'] . ' ' . $truckDriver['nazwisko'];

    if ($truckDriver === false) {
        echo logError(" - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu: $t");
        exit(1);
    }


    // record all in database
    foreach ($messages as $msg) {

        $type = $msg[0];
        $m = $msg[1];

        switch ($type) {

            // single location
            case "p":
                recDbPosition($samochod_id, $m[0], $m[1], $m[2]);
                break;

            // text message
            case "w":
                $n_poz = recDbPosition($samochod_id, $m[0], $m[1], $m[2]);
                $o_poz = recDbPosition($samochod_id, null, null, $recivTime);
                recDbTextMsg($samochod_id, $kierowca, $n_poz, $o_poz, $m[3], $pic);
                array_push($recivConfirm, [$m[0], $recivTime]);
                break;

            // part of divided sms message
            case "s":
                break;

            // position where the telephone received message from the server
            case "q":
                $o_poz = recDbPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'o_poz', 'id=$1', array($o_poz, $m[3]));
                break;

            // position where the telephone showed message from the server
            case "y":
                $c_poz = recDbPosition($samochod_id, $m[0], $m[1], $m[2]);
                sqlUpdate('pozycjaOdbioruWiad', 'smartloc.wiadomosc', 'c_poz', 'id=$1', array($c_poz, $m[3]));
                break;
        }
    }

    BazaPg::Commit();


    sendRecivConfirm($recivConfirm);
    sendPendingMsgs($phone);
}
