<?php

//------------------------------------------------------------------------------
function getPhoneData($phone) {

    $phoneData = selTruckDriver($phone);

    if ($phoneData === false) {
        echo logError(' - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu:' . $t);
        exit(1);
    }
    $phoneData['telefon'] = $phone;
    return $phoneData;
}
