<?php

require $ROOT . 'database\database_zapytania_gotowe.php';
require $ROOT . '0000_daj_wiad_do_wyslania.php';
require $ROOT . '0000_kompresja.php';
//require $ROOT . 'phone_msg\receive_from_phone.php';
//require $ROOT . '0030_daj_samoch_tel.php';
//------------------------------------------------------------------------------
if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {

    $trucks = sanitizeText($_POST['samochody']);
    $msg = sanitizeText($_POST['tekst']);

    receiveMsgFromOffice($trucks, $msg);
}

//------------------------------------------------------------------------------
function receiveMsgFromOffice($trucks, $msg) {

    $sendTime = time();

    session_start();
    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];
    $truckArr = explode(",", $trucks);


    // get files received with the message
    $pix = [];
    if (isset($_FILES) && !empty($_FILES)) {
        require $ROOT . '0014_zapisz_zdjecia.php';
        $pix = recordPixHttp($truckArr[0]);
    }

    $pic = null;
    if (count($pix) > 0)
        $pic = $pix[0];


    // record all in database
    $messages = [];
    $i = 0;


    foreach ($truckArr as $regNo) {

        BazaPg::Begin();
        $samochod_id = sqlSelect('', "public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array($regNo));

        if ($samochod_id === null) {
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo";
            logError(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo");
        }
        else {
            $messages[$i][0] = (int) $samochod_id;

            $n_poz = insIdCzasWiadBiura($samochod_id, $sendTime);

            $wiadomosc_id = insIdNewMsg($samochod_id, 0, $author, $n_poz, $msg, $pic);

            $messages[$i][1] = (int) $wiadomosc_id;

            $i++;
        }

        BazaPg::Commit();
    }


    // send all msgs to all drivers
    if ($i > 0) {
        require $ROOT . 'phone_msg\send_to_phone.php';

        foreach ($messages as $m) {
            sendMsgToTruck($m[0], $m[1], $sendTime, $author, $msg, $pic);
        }
    }
}
