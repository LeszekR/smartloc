<?php

//------------------------------------------------------------------------------
function getPhoneData($phone) {

    $phoneData = selTruckDriver($phone);

    if ($phoneData === false)
        logError(' - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu:' . $t);
    else
        $phoneData['telefon'] = $phone;

    return $phoneData;
}
