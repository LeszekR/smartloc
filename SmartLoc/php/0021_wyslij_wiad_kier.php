<?php
require '0000_kompresja.php';

//------------------------------------------------------------------------------
function sendToPhone($phone, $msg, $waitForConf) {

    // kompresja stringu GZIP
    $msg = packMsg($msg);

    // wyslanie PROWIZORKA DO TESTÓW - TU POTRZEBA ZREALIZOWAĆ PROTOKÓŁ
    // ... protokół (czekanie na potwierdzenie itd)...
    $method = 'http';
    

    switch ($method) {
        case 'http':
            echo $msg;
            break;

        case 'push':
            pushToPhone($phoneIdentifier, $mesg);
            break;

        case 'sms':
            smsToPhone($phone, $msg);
            break;
    }
}

//------------------------------------------------------------------------------
function smsToPhone($phone, $msg) {
    
}

//------------------------------------------------------------------------------
function pushToPhone($phone, $msg) {

    // ==> zapisać klucz w bazie
    /* prowizorka */ $key = 'AIzaSyBft-RRY2hQZ2XlX6vwhv7poBUuS0jfFXs';


    $firebaseId = sqlSelect('smartloc.kierowca_monitorowany', 'firebase_id', "telefon = $phone");

    if (!$firebaseId) {
        // ==> obsłużyć brak firebase_id
        // ==> obsłużyć pobieranie i zapisywanie firebase_id
    }

    $data = array(
        'to' => $firebaseId,
        'data' => array(
            'message' => $msg,
        )
    );

    $s = curl_init();

    curl_setopt($s, CURLOPT_URL, 'https://fcm.googleapis.com/fcm/send');
    curl_setopt($s, CURLOPT_HTTPHEADER, array('Content-Type:application/json', 'Authorization:key=' . $key));
    curl_setopt($s, CURLOPT_RETURNTRANSFER, true);

    curl_setopt($s, CURLOPT_POST, true);
    curl_setopt($s, CURLOPT_POSTFIELDS, json_encode($data));

    $output = curl_exec($s);
    $status = curl_getinfo($s, CURLINFO_HTTP_CODE);
    curl_close($s);

    $response = json_decode($output);
    return $response->message_id;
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
