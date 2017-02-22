<?php

require '0000_baza_zapytania_gotowe.php';
require '0000_kompresja.php';
require '0000_daj_wiad_do_wyslania.php';
require '0021_wyslij_wiad_telef.php';

//------------------------------------------------------------------------------
if (isset($_POST['nr_zlec_naszego']) && !empty($_POST['nr_zlec_naszego'])) {

    $ordNo = sanitizeText($_POST['nr_zlec_naszego']);

    $orderMsg = prepareTransportOrder($ordNo);

    session_start();
    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];

    BazaPg::Begin();
    $samochod_id = selTruckId($ordNo);
    $phone = selPhone($samochod_id);
    $n_poz = insIdCzasWiadBiura($samochod_id, time());
    $wiadomosc_id = insIdNewMsg($samochod_id, 0, $author, $n_poz, $orderMsg, null);
    BazaPg::Commit();

    $orderMsg = 'z' . $wiadomosc_id . '*' . $orderMsg;
    

//    sendToPhone($phone, $orderMsg, 'push');

    echo $orderMsg;
}    

