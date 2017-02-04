<?php

require '0000_push_to_desktop.php';
require '0003_daj_slownik.php';
require_once './Send.php';

//------------------------------------------------------------------------------
function sendToPhone($phone, $msg, $method, $nAttempts, $interval = null) {

    if ($interval === null)
        $interval = getGlobalVar('czekaj_na_odb_wiadomosci');

    // string GZIP compression
    $msgPacked = packMsg($msg);

    // send string of messages
    switch ($method) {
        case 'http':
            echo $msgPacked;
            break;

        case 'push':
            pushToPhone($phone, $msgPacked);
            break;

        case 'sms':
            smsToPhone($phone, $msgPacked);
            break;
    }

    $nAttempts --;

    // switch to sending via sms - if http unsuccessful & no network reaction from the phone
    if ($nAttempts === 0 && $method !== 'sms' /* && $phoneNetworkOff */) {
        $nAttempts = getGlobalVar('n_prob_wyslania_sms');
        $method = 'sms';
    }

    // wait for confirmation of reception
    if ($nAttempts) {
        
//        $send = new Send();
//        $send->run();
//    }

        sleep($interval);
//        echo '<br><br>';

        // get all pending msgs and sms-gaps
        $msg = preparePendingMsgsSms($phone);

        if ($msg !== '')
            sendToPhone($phone, $msg, $method, $nAttempts, $interval);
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

    if ($phone === null)
        $phone = selPhone($samochod_id);

    // ==> OBSŁUŻYC  brak telefonu w bazie
    if (!$phone) {
        $slownik = dajSlownik(false);
        echo $slownik['brak_telefonu'] . ' ' . $phone . '.';
        exit(1);
    }

    $msg = prepareMsg($msgId, $author, $sendTime, $text);

    pushToPhone($phone, $msg);
}
