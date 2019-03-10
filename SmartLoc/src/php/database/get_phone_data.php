<?php

//------------------------------------------------------------------------------
function getPhoneData($phone) {

    $phoneData = selTruckDriver($phone);    // jeżeli nic nie znaleziono: $phoneData == false

    if ($phoneData === false)
        logErrorDb(' - zapisywanie wiadomości od kierowcy - nie znaleziono w bazie kierowcy dla telefonu:' . $phone);
    else
        $phoneData['telefon'] = $phone;

    return $phoneData;
}
