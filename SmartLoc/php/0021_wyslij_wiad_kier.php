<?php

require '0000_kompresja.php';

//------------------------------------------------------------------------------
function sendToPhone($phone, $msg, $waitForConf) {

    // kompresja stringu GZIP
    $msg = packMsg($msg);

    // Prowizorka
    echo $msg;

    // wyslanie PROWIZORKA DO TESTÓW - TU POTRZEBA ZREALIZOWAĆ PROTOKÓŁ
    // ... protokół (czekanie na potwierdzenie itd)...
    // wysłanie siecią - PUSH
    // wysłanie przez sms
}

//------------------------------------------------------------------------------
function sendMsgToDriver($telefon, $samochod_id, $wiadomosc_id, $nadawca = '', $msg = '') {

    if ($telefon === null || $telefon === '') {
        BazaPg::Begin();
        $telefon = sqlSelect("public.sl_kierowca", "telefon", "samochod_id = $samochod_id");
        if ($wiadomosc_id !== null || $wiadomosc_id !== '')
            $msgData = sqlSelect("smartloc.wiadomosc", "nadawca, tresc", "id = $wiadomosc_id");
        BazaPg::Commit();
    }

    if ($wiadomosc_id !== null || $wiadomosc_id !== '') {
        $nadawca = $msgData['nadawca'];
        $msg = $msgData['tresc'];
    }

    // DOKOŃCZYĆ ....
//    $wiadomosc = sqlSelect('smartloc.wiadomosc', 'nadawca, ....... pobrać czas n_poz', $warunki, $wartosci)
//
        sendToPhone($telefon, $msg, true);
}

//------------------------------------------------------------------------------
function sendMessagesToDriver($phone, $messagesArr) {
    $msgReady = '';

    foreach ($messagesArr as $m) {

//        // ==> POPRAWIĆ - odkomentowac usuwanie ostatnich 2 cyfr
//        // kompresja czasu - odcięcie ostatnich 2 cyfr
//        $czas = $w['czas_nad'];
//        $czas = substr($czas, 0, strlen($czas) - 2);

        // string wiadomości
        $msgReady .= '^a' . $m['id'] . '*' . $m['czas_nad'] . '*' . $m['nadawca'] . '*' . $m['tresc'];
    }
    sendToPhone($phone, substr($msgReady, 1), true);
}

//------------------------------------------------------------------------------
function sendReceivConfirm($phone, $recivConfirmArr) {

    // ==> UZUPEŁNIĆ : odciąć nadmiarowe 2 znaki na końcu czasów odebrania
    // ==> być może zmienić format tej wiadomości - jeden czas i wiele id (czasów nad) wiad z telefonu

    $conf = '';
    foreach ($recivConfirmArr as $r) {
        $conf .= '^' . $r[0] . 'o' . $r[1];
    }
    sendToPhone($phone, substr($conf, 1), false);
}
