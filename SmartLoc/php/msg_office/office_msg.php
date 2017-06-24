<?php
session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . '/php/database/database_ready_functions.php';
require $ROOT . '/php/msg_office/get_pendig_msgs.php';
require $ROOT . '/php/utils/compression.php';

//------------------------------------------------------------------------------
if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {

    $trucks = sanitizeText($_POST['samochody']);
    $msg = sanitizeText($_POST['tekst']);

    receiveMsgFromOffice($trucks, $msg);
}

//------------------------------------------------------------------------------
function receiveMsgFromOffice($trucks, $msg) {

    $ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    
    $sendTime = time();

    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];
    $truckArr = explode(",", $trucks);


    // get files received with the message
    $pix = [];
    if (isset($_FILES) && !empty($_FILES)) {
        require $ROOT . '/php/database/record_pics.php';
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
//        $samochod_id = sqlSelect('', "public.sl_samochod", "samochod_id", "sam_nr_rej = $1", array($regNo));
        $truckData = selTruckIdPhone($regNo);


        if ($truckData === false) {
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo";
            logError(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo");
        }
        else {
            $samochod_id = $truckData['samochod_id'];
            $telefon = $truckData['telefon'];
            
            $messages[$i][0] = (int) $samochod_id;

            $n_poz = insOfficeMsgTime($samochod_id, $sendTime);

            $wiadomosc_id = insIdOfficeMsg($samochod_id, $telefon, 0, $author, $n_poz, $msg, $pic);

            $messages[$i][1] = (int) $wiadomosc_id;

            $i++;
        }

        BazaPg::Commit();
    }


    // send all msgs to all drivers
    if ($i > 0) {
//        require $ROOT . '/php/utils/dictionary.php';
        require $ROOT . '/php/msg_phone/send_to_phone.php';

        foreach ($messages as $m) {
            sendMsgToTruck($m[0], $m[1], $sendTime, $author, $msg, $pic);
        }
    }
}
