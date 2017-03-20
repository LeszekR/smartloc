<?php

//------------------------------------------------------------------------------
if (isset($_GET['telefon']) && !empty($_GET['telefon'])) {

    require_once 'baza_danych/0000_baza_zapytania_proste.php';
    require_once '0021_wyslij_wiad_telef.php';
    require_once 'utils/password_generator.php';

    // czy w bazie jest ok na wysłanie sms aktywującego
    $phone = sanitizeText($_GET['telefon']);

    if (selSendPassword($phone)) {

        // wygeneruj hasło
        
         
        // zahaszuj i zapisz hasło w bazie
    }
}