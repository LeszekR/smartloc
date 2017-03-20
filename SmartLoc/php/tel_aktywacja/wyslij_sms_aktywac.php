<?php

//------------------------------------------------------------------------------
// czy jest nr telefonu w zapytaniu
if (isset($_GET['telefon']) && !empty($_GET['telefon'])) {

    require_once 'baza_danych/0000_baza_zapytania_proste.php';
    require_once '0003_daj_slownik.php';
    require_once '0021_wyslij_wiad_telef.php';

    $phone = sanitizeText($_GET['telefon']);
    $langId = sanitizeText($_GET['jezyk']);

    $language = selPhoneLanguage($phone);
    $dic = dajSlownik(false, $language);
    $msg = $slownik['sms_aktywacja'] . getGlobalVar('apk_instal_url');

//    sendToPhone($phone, $msg, 'sms');
    sendToPhone($phone, $msg, 'push');
}
