<?php

require $ROOT . 'database/database_zapytania_gotowe.php';
require $ROOT . '0000_kompresja.php';
require $ROOT . '0000_daj_wiad_do_wyslania.php';
require $ROOT . 'phone_msg/send_to_phone.php';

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
    $wiadomosc_id = insIdNewMsg($samochod_id, 0, $author, $n_poz, $version, null);
    BazaPg::Commit();
    
    $orderSent = insIdOrderSent($wiadomosc_id, $ordNo, $orderMsg);

    $orderMsg = 'z' . $wiadomosc_id . '*' . $orderMsg;
    

    sendToPhone($phone, $orderMsg, 'push');

//    echo $orderMsg;
}    

