<?php

require '0000_baza_zapytania_gotowe.php';
require '0000_daj_wiad_do_wyslania.php';
require '0000_kompresja.php';
//require '0013_wiad_telef.php';
//require '0030_daj_samoch_tel.php';
//------------------------------------------------------------------------------
if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {

    $trucks = sanitizeText($_POST['samochody']);
    $msg = sanitizeText($_POST['tekst']);

    receiveMsgFromOffice($trucks, $msg);
}

//------------------------------------------------------------------------------
function receiveMsgFromOffice($trucks, $msg) {

//    $sendTime = time();
    $date = new DateTime(null, new DateTimeZone('Europe/Amsterdam'));
    $sendTime = $date->getTimestamp() + $date->getOffset();

    session_start();
    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];
    $truckArr = explode(",", $trucks);


    // get files received with the message
    $pix = [];
    if (isset($_FILES) && !empty($_FILES)) {
        require '0014_zapisz_zdjecia.php';
        $pix = recordPixHttp($truckArr[0]);
    }

    // record all in database
    $messages = [];
    $i = 0;

    $pic = null;
    if (count($pix) > 0)
        $pic = $pix[0];


    foreach ($truckArr as $regNo) {

        BazaPg::Begin();
        $samochod_id = sqlSelect('', "public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array($regNo));

        if ($samochod_id === null) {
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo";
            logError(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo");
        }
        else {
            $messages[$i][0] = (int) $samochod_id;

            $kolumny = "samochod_id, c";
            $parametry = "$1, $2";
            $wartosci = array($samochod_id, $sendTime);
            $n_poz = sqlIndeksInsert("czasWiadBiura", "smartloc.pozycja", $kolumny, $parametry, $wartosci);

            $kolumny = "samochod_id, od_kierowcy, nadawca, n_poz, tresc, zdjecie";
            $parametry = "$1, $2, $3, $4, $5, $6";
            $wartosci = array($samochod_id, 0, "$author", $n_poz, "$msg", $pic);
            $wiadomosc_id = sqlIndeksInsert("wiadomoscBiuraN", "smartloc.wiadomosc", $kolumny, $parametry, $wartosci);

            $messages[$i][1] = (int) $wiadomosc_id;

            $i++;
        }

        BazaPg::Commit();
    }


    // send all msgs to all drivers
    if ($i > 0) {
        require '0021_wyslij_wiad_telef.php';

        foreach ($messages as $m) {
            sendMsgToTruck($m[0], $m[1], $sendTime, $author, $msg, $pic);
        }
    }
}
