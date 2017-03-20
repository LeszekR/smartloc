<?php

//------------------------------------------------------------------------------
if (isset($_POST['w']) && !empty($_POST['w'])) {

    // nie ma nr telefonu lub hasła
    if (!isset($_POST['t'])) {
        header('HTTP/1.1 401 Access Denied');
        echo 'Brak telefonu lub hasła. Serwer odrzucił połączenie http.'
        . '\n'
        . 'Missing phone No. or password. The server rejected http connection.';
    }


    // jest nr telefonu i hasło
    else {
        require 'baza_danych/0000_baza_zapytania_gotowe.php';
        require '0000_kompresja.php';
        require '0030_daj_samoch_tel.php';

        $phone = sanitizeText($_POST['t']);
//      /* ==> PROWIZORKA DO TESTÓW */ $phone = '607572007';
        /* ==> PROWIZORKA DO TESTÓW */ $phone = '692704802';
        $password = sanitizeText($_POST['p']);
        $hash = selPhonePassword($phone);

        
        // wrong password - message for the driver
        if (!password_verify($password, $hash)) {
            header('HTTP/1.1 401 Access Denied');
            echo 'Błąd hasła. Serwer odrzucił połączenie http. Zadzwoń do biura - potrzebny nowy sms aktywacyjny.'
            . '\n'
            . 'Wrong password. Server rejected http connection. Call the office - new activation sms is necessary.';
        }


        // password ok - proceed with recording and responsing to the msg
        else {

            require '0000_daj_wiad_do_wyslania.php';
            require '0013_wiad_telef.php';

            // *** get string + pix from http message
            // get message 
            $messages = sanitizeText($_POST['w']);


            // get the truck id and the driver's name from database
            $phoneData = getPhoneData($phone);
            $samochod_id = $phoneData['samochod_id'];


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


            // *** record the message in db and prepare reception confs.
            receiveMsgFromPhone($phoneData, $messages, 'http', $pic);
        }
    }
}
