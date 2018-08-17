<?php

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
//require $ROOT . './src/php/utils/dictionary.php';

//------------------------------------------------------------------------------
function sendToPhone($phone, $msg, $method) {

    // TODO: usunąć po testach ********************************************
    if ($method === 'sms') {
        $method = 'http';
//        $method = 'push';
    }
    // ********************************************************************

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
}

//------------------------------------------------------------------------------
function smsToPhone($phone, $msg) {
    $smsArr = &prepareSms($msg);

    // TODO ==> UZUPEŁNIĆ: wysłać części sms po kolei smsami
//    foreach ($smsArr as $sms)
//        ......
}

//------------------------------------------------------------------------------
function pushToPhone($phone, $msg) {

    $key = getGlobalVar('firebase_key');
    $firebaseId = selFirebaseId($phone);

    // msg for the forwarder - no firebase id in the database for this phone
    if (!$firebaseId) {
        $slownik = dajSlownik(false);
        echo $slownik['brak_firebase'] . ' ' . $phone . '.<br>';
        return;
    }

    $data = array(
        'to' => $firebaseId,
        'data' => array('w' => $msg)
    );

    $s = curl_init();

    curl_setopt($s, CURLOPT_URL, 'https://fcm.googleapis.com/fcm/send');
    curl_setopt($s, CURLOPT_HTTPHEADER, array('Content-Type:application/json', 'Authorization:key=' . $key));
    curl_setopt($s, CURLOPT_RETURNTRANSFER, true);

    curl_setopt($s, CURLOPT_POST, true);
    curl_setopt($s, CURLOPT_POSTFIELDS, json_encode($data));

    curl_setopt($s, CURLOPT_SSL_VERIFYHOST, 0);
    curl_setopt($s, CURLOPT_SSL_VERIFYPEER, 0);
    
    $output = curl_exec($s);
    $status = curl_getinfo($s, CURLINFO_HTTP_CODE);
    $err = curl_error($s);
    curl_close($s);

    $response = json_decode($output);
    return $response->multicast_id;
}

