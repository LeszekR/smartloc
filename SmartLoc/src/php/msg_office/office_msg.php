<?php

session_start();

//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require __DIR__ . '/../database/database_ready_functions.php';
require __DIR__ . '/../msg_office/get_pendig_msgs.php';
require __DIR__ . '/../utils/compression.php';

//------------------------------------------------------------------------------
if (isset($_POST['samochody']) && !empty($_POST['samochody'])) {
    $trucks = sanitizeText($_POST['samochody']);

    $msg = '';
    if (isset($_POST['tekst']) && !empty($_POST['tekst']))
        $msg = sanitizeText($_POST['tekst']);

    $short = '';
    if (isset($_POST['skrot']) && !empty($_POST['skrot']))
        $short = sanitizeText($_POST['skrot']);

    receiveMsgFromOffice($trucks, $msg, $short);
}

//------------------------------------------------------------------------------
function receiveMsgFromOffice($trucks, $msg, $short) {

    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require __DIR__ . '/../utils/dictionary.php';

    $sendTime = time();

    $author = $_SESSION['imie'] . ' ' . $_SESSION['nazwisko'];
    $truckArr = explode(",", $trucks);


    // get files received with the message
    $pix = [];
    if (isset($_FILES) && !empty($_FILES)) {
        require __DIR__ . '/../data_record/record_pics.php';
        $pix = recordPixHttp($truckArr[0]);
    }

    $pic = null;
    if (count($pix) > 0)
        $pic = $pix[0];


    // record all in database
    $msgLangVersions = ['pl' => '', 'en' => '', 'fr' => '', 'de' => ''];
    $noFirebase = '';
    $messages = [];
    $i = 0;


    foreach ($truckArr as $regNo) {

        BazaPg::Begin();
        $truckDataArr = selTruckIdPhone($regNo);


        if ($truckDataArr === false) {
            BazaPg::Rollback();       
            logErrorDb(" - nowa pozycja. Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo");
            echo "Nie znaleziono w bazie id samochodu dla nr rejestr.: $regNo<br>";
            continue;
        }

        $samochod_id = $truckDataArr['samochod_id'];
        $telefon = $truckDataArr['telefon'];


        // no firebase id for the phone
        $firebaseId = selFirebaseId($telefon);
        if ($firebaseId === null) {
            $noFirebase .= '<br>' . $regNo . ' -> ' . $telefon;
            continue; 
        }


        $messages[$i][0] = $telefon;


        // 'kp' = request for present location
        if ($short !== 'kp') {

            // a pre-prepared standard text
            if ($short !== '') {
                $driverLang = selPhoneLanguage($telefon);
                if ($msgLangVersions[$driverLang] === '') {
                    $dictionary = dajSlownik(false, $driverLang);
                    $msgLangVersions[$driverLang] = $dictionary[$short];
                }
                $msg = $msgLangVersions[$driverLang];
            }

            $n_poz = insOfficeMsgTime($samochod_id, $sendTime);
            $wiadomosc_id = insIdOfficeMsg($samochod_id, $telefon, 0, $author, $n_poz, $msg, $pic);

            $messages[$i][1] = (int) $wiadomosc_id;
        }

        $i++;

        BazaPg::Commit();
    }


    // send all msgs to all drivers
    if ($i > 0) {
        require __DIR__ . '/../msg_phone/send_to_phone.php';

        if ($short === 'kp') {
            foreach ($messages as $m) {
                sendToPhone($m[0], 'kp', 'push');
            }
        }
        else {
            foreach ($messages as $m) {
                $msgStr = prepareMsg($m[1], $sendTime, $author, $msg, $pic);
                sendToPhone($m[0], $msgStr, 'push');
                setCronSms($telefon__, true);
            }
        }
    }


    // info to the office about lacking firebase id's
    if ($noFirebase !== '') {
        echo dajSlownik(false)['brak_firebase'] . '<br><br>' . $noFirebase;
    }
}

//------------------------------------------------------------------------------
//function sendMsgToTruck($samochod_id, $msgId, $sendTime = null, $author = null, $msg = null, $pic = null) {
function sendMsgToTruck($phone, $msgId, $sendTime = null, $author = null, $msg = null, $pic = null) {

    $msgStr = prepareMsg($msgId, $sendTime, $author, $msg, $pic);
    sendToPhone($phone, $msgStr, 'push');

    // take care of cron to send the message via sms if receiv. conf. does not come soon enough
    // *** set "cron_sms = true"
    setCronSms($phone, true);
}
