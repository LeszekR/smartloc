<?php

require '0000_push_to_desktop.php';
require '0003_daj_slownik.php';

//------------------------------------------------------------------------------
function sendToPhone($phone, $msg, $method, $nAttempts) {

    // string GZIP compression
    $msg = packMsg($msg);


    // send string of messages
    switch ($method) {
        case 'http':
            echo $msg;
            break;

        case 'push':
            pushToPhone($phone, $msg);
            break;

        case 'sms':
            smsToPhone($phone, $msg);
            break;
    }


    // wait for reception confirmation
    $nAttempts --;
    if ($nAttempts) {
        $interval = getGlobalVar('czekaj_na_odb_wiadomosci');
        sleep($interval);


        // get all pending msgs and sms gaps to be filled
        $sendAll = [];

        $pendingMsgs = selPendingMsgs($phone);
        if ($pendingMsgs)
            array_push($sendAll, preparePendingMsgs($pendingMsgs));

        $smsGaps = selSmsGaps($phone);
        if ($smsGaps)
            array_push($sendAll, prepareSmsGaps($smsGaps));


        // repeat sending messages and/or request for sms gaps
        if (count($sendAll)) {

            $sendAllString = '';
            foreach ($sendAll as $str)
                $sendAllString .= '^' . $str;

            sendToPhone($phone, substr($sendAllString, 1), $method, $nAttempts);
        }
    }
}

//------------------------------------------------------------------------------
function smsToPhone($phone, $msg) {
    
}

//------------------------------------------------------------------------------
function pushToPhone($phone, $msg) {

    $key = getGlobalVar('firebase_key');
    $firebaseId = selFirebaseId($phone);

    // msg for the forwarder - no firebase id id database for this phone
    if (!$firebaseId) {
        $slownik = dajSlownik(false);
        echo $slownik['brak_firebase'] . ' ' . $phone . '.';
        exit(1);
    }

    // send the message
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
function sendMsgToDriver($phone, $samochod_id, $msgId, $author = '', $sendTime = '', $text = '') {

    if ($phone === null) {
        $phone = sqlSelect('', "public.sl_kierowca", "telefon", "samochod_id = $1", array($samochod_id));
    }

    // ==> OBSŁUŻYC  brak telefonu w bazie

    $msg = prepareMsg($msgId, $author, $sendTime, $text);

    pushToPhone($phone, $msg);
}
