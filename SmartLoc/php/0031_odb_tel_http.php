<?php

//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    require '0000_baza_zapytania_gotowe.php';

    // ==> WYMIENIĆ na pobieranie telefonu z otwartej sesji
//    session_start();
//    $phone = sanitizeText($_SESSION['phone']);
//    /* prowizorka */ $phone = '692704802';
    /* prowizorka */ $phone = '607572007';



    // get the truck id and the driver's name from database
    $truckDriver = selTruckDriver($phone);
    if ($truckDriver === false) {
        echo logError(' - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu:' . $t);
        exit(1);
    }
    $samochod_id = $truckDriver['samochod_id'];
    $kierowca = $truckDriver['imie'] . ' ' . $truckDriver['nazwisko'];


    // *** get string + pix from http message
    // unpack zip and trasnform messages into array
    require '0000_kompresja.php';
    $messages = sanitizeText($_POST['w']);


    // record pictures if any have been received too
    $pix = [];
    $pic = null;
    if (isset($_FILES) && !empty($_FILES)) {

        $regNo = selRegNo($samochod_id);

        if ($regNo === false) {
            echo logError(' - zapisywanie zdjęcia od kierowcy - '
                    . 'nie znaleziono w bazie samochodu dla samochod_id: ' . $samochod_id);
        }
        else {
            require '0014_zapisz_zdjecia.php';

            $orderNo = selOrderNo($regNo);
            if ($orderNo) {
                $pix = recordPixHttp($orderNo);
            }
            else {
                $pix = recordPixHttp($regNo);
            }
        }
    }
    if (count($pix)) {
        $pic = $pix[0];
    }


    // *** get pending-msgs + sms-gaps + pix - all
    $sendAll = &getPendingMsgsSms($phone, false);

    
    // *** if there is anything to send => set "cron_sms = true"
    if (count($sendAll))
        setCronSms($phone, true);


    // *** record the message in db and prepare reception confs.
    require '0013_wiad_telef.php';
    receiveMsgFromPhone($phone, $messages, 'http', $sendAll);
}
