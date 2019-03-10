<?php

receiveMsgFromPhone();

//------------------------------------------------------------------------------
function receiveMsgFromPhone() {

    //$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
    require __DIR__ . '/../database/database_ready_functions.php';
//    require __DIR__ . '/../utils/dictionary.php';
    require __DIR__ . '/../msg_phone/receive_from_phone.php';
    require __DIR__ . '/../msg_phone/send_to_phone.php';
    require __DIR__ . '/../utils/compression.php';
    require __DIR__ . '/../utils/send_http_response.php';

    $logId = 'receiveMsgFromPhone()';

    $newPassword = false;


    // phone missing - exit
    if (!isset($_POST['t'])) {
        sendHttpResponse(400, 'brak_tel_w_http');
    }

    // get phone data from DB - exit if missing
    require __DIR__ . '/../database/get_phone_data.php';

    $phone = sanitizeText($_POST['t']);
    logDebug($logId . ' phone: ' . $phone);
    $phoneData = getPhoneData($phone);
    if ($phoneData === false) {
        sendHttpResponse(400, 'brak_tel_w_db');
    }

    // password missing - send new password, checking if it's allowed first
    if (!isset($_POST['p'])) {
        $newPassword = true;
    }

    // password empty - exit
    else if (empty($_POST['p'])) {
        sendHttpResponse(400, 'brak_hasla_w_http');
    }

    // check the password - exit if incorrect
    else {
        $password = sanitizePassword($_POST['p']);
        $hash = selPhonePassword($phone);
        if (!password_verify($password, $hash)) {
            sendHttpResponse(401, 'blad_hasla_http');
        }
    }

    // no message - exit
    if (!isset($_POST['w']) || empty($_POST['w'])) {
        sendHttpResponse(400, 'brak_wiadomosci_http');
    }



    // *** get string + pix from http message
    // get message 
    $message = sanitizeText($_POST['w']);

    //--------------------------------------------------------------------------
    // request for new password
    if ($newPassword) {
        require __DIR__ . '/../msg_phone/passw_phone_request.php';
        $newPosition = phonePasswRequest($phoneData, $message);
    }


    //--------------------------------------------------------------------------
    // regular msg traffic
    else {

        // get the truck id and the driver's name from database
        $samochod_id = $phoneData['samochod_id'];


        // record pictures if any have been received too
        $pix = [];
        $pic = null;
        if (isset($_FILES) && !empty($_FILES)) {

            $regNo = selRegNo($samochod_id);

            if ($regNo === false) {
                logErrorDb(' - zapisywanie zdjęcia od kierowcy - nie znaleziono w bazie samochodu dla samochod_id: ' . $samochod_id);
                BazaPg::Rollback();
            }
            else {
                require __DIR__ . '/../data_record/record_pics.php';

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
        $newPosition = msgFromPhone($phoneData, $message, 'http', $pic);
    }


    // update estimated time to the next route stop duration 
    if ($newPosition) {
        require __DIR__ . '/../map_functions/route_duration.php';
        newRouteDuration($phoneData['samochod_id']);
    }

    // TODO PRZETESTOWAĆ!!!
    sendHttpResponse(200);
}
