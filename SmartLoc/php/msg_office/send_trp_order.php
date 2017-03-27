<?php

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_ready_functions.php';
require $ROOT . '/php/utils/compression.php';
require $ROOT . '/php/msg_office/get_pendig_msgs.php';
require $ROOT . '/php/msg_phone/send_to_phone.php';

//------------------------------------------------------------------------------
if (isset($_POST['nr_zlec_naszego']) && !empty($_POST['nr_zlec_naszego'])) {

    $ordNo = sanitizeText($_POST['nr_zlec_naszego']);

    $orderMsg = prepareTransportOrder($ordNo);

    session_start();
    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];

    $samochod_id = selTruckId($ordNo);
    $phone = selPhone($samochod_id);
    $version = selLastVersion($ordNo) + 1;
    $version = 'Zlecenie: ' . $ordNo . ' (v. ' . $version . ')';
    
    BazaPg::Begin();
    $n_poz = insIdCzasWiadBiura($samochod_id, time());
    $wiadomosc_id = insIdOfficeMsg($samochod_id, $phone, 0, $author, $n_poz, $version, null);
    BazaPg::Commit();
    
    $orderSent = insIdOrderSent($wiadomosc_id, $ordNo, $orderMsg);

    $orderMsg = 'z' . $wiadomosc_id . '*' . $orderMsg;
    

    sendToPhone($phone, $orderMsg, 'push');

//    echo $orderMsg;
}    

