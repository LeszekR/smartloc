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
            pushToPhone($phoneIdentifier, $msg);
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


    $firebaseId = sqlSelect('smartloc.kierowca_monitorowany', 'firebase_id', "telefon = $1", array($phone));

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
function sendMsgToDriver($telefon, $samochod_id, 
                         $msgId, 
                         $author = '', $sendTime = '', $text = '') {

    if ($telefon === null) {
        $telefon = sqlSelect("public.sl_kierowca", "telefon", "samochod_id = $1", array($samochod_id));
    }
    
    // ==> OBSŁUŻYC  brak telefonu w bazie
    
    $msgReady = prepareMsg($id, $msgId, $author, $sendTime, $text);

    sendToPhone($telefon, $msgReady, true);
}

//------------------------------------------------------------------------------
function prepareMessages($messagesArr) {
    $msgReady = '';
    foreach ($messagesArr as $msg) {
        $msgReady .= '^' . prepareMsg($msg['id'], $msg['czas_nad'], $msg['nadawca'], $msg['tresc']);
    }
    return substr($msgReady, 1);
}

////------------------------------------------------------------------------------
//function sendReceivConfirms($phone, $recivConfirmArr) {
//
//    $conf = cutTimeString($r[1]);
//    foreach ($recivConfirmArr as $r) {
//        $conf .= '*' . 'o' . $r[0];
//    }
//    sendToPhone($phone, substr($conf, 1), false);
//}

//------------------------------------------------------------------------------
function prepareMsg ($id, $author = null, $sendTime = null, $text = null) {

    if ($text === null) {
        $sql = "SELECT c AS czas_nad, nadawca, tresc 
                FROM 
                    (SELECT nadawca, n_poz, tresc
                    FROM smartloc.wiadomosc
                    WHERE id = $1) w
                
                LEFT JOIN smartloc.pozycja
                ON pozycja.id = w.n_poz";

        $msgData = BazaPg::sqlZapytanie('wiadomoscOdSerwera', $sql, $id);

        $author = $msgData['nadawca'];
        $sendTime = cutTimeString($msgData['czas_nad']);
        $text = $msgData['tresc'];
   }
    
    return 'a' . $id . '*' . $sendTime . '*' . $author . '*' . $text;
}

//------------------------------------------------------------------------------
function cutTimeString($time) {
// ==> POPRAWIĆ - odkomentowac usuwanie ostatnich 2 cyfr
//    return substr($time, 0, strlen($time) - 2);
    return $time;
}