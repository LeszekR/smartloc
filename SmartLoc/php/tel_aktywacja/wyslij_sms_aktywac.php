<?php

//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (isset($_GET['telefon']) && !empty($_GET['telefon'])) {

    require_once 'baza_danych/0000_baza_zapytania_gotowe.php';
    require_once '0003_daj_slownik.php';
    require_once '0021_wyslij_wiad_telef.php';

    $phone = sanitizeText($_GET['telefon']);

    $language = selPhoneLanguage($phone);
    $dictionary = dajSlownik(false, $language);
    $msg = $dictionary['sms_aktywacyjny'] . ' ' . getGlobalVar('url_instalacji_apk');

    sendToPhone($phone, $msg, 'sms');
}
