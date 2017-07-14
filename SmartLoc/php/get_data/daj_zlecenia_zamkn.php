<?php

//session_start();
//
//$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
//require $ROOT . '/php/database/database_ready_functions.php';
//
//
////------------------------------------------------------------------------------
//$grupa_id = $_SESSION['grupa_id'];
//
//
//$data = '';
//if ($grupa_id === 1 || $grupa_id === 2 || $grupa_id === 3 || $grupa_id === 4) {
//    $data = dajZleceniaZamkn($grupa_id);
//}
//else {
//    exit(1);
//}
//
//sendHttp(makeJson($data, 'zleceniaZamkn'));

//------------------------------------------------------------------------------
// pobranie zestawu danych zależnych od grupy i firmy użytkownika
function kryteriaZlecZamkn($grupa_id) {

    $warunki;
    $czyjTermin;
    
    if ($grupa_id !== 4) {
        $czyjTermin = 'przewoznik';
    }
    else {
        $czyjTermin = 'klient';
    }
    
    
    if (isset($_GET['nr_nasz']) && !empty($_GET['nr_nasz'])) {
        $warunki = ' AND nr_zlec_naszego = ' . sanitizeText($_GET['nr_nasz']);
    }
    else if (isset($_GET['nr_klienta']) && !empty($_GET['nr_klienta'])) {
        $warunki = ' AND nr_zlec_klienta = ' . sanitizeText($_GET['nr_klienta']);
    }
    else {
        if (isset($_GET['od']) && !empty($_GET['od'])) {
            $warunki = ' AND ' .
                    $czyjTermin . "_zal_data >= '" . sanitizeText($_GET['od']) . "'::date" .
                    $czyjTermin . "_rozl_data <= '" . sanitizeText($_GET['do']) . "'::date";
        }
        
        if (isset($_GET['klient']) && !empty($_GET['klient'])) {
            $warunki .= " AND klient = '" . sanitizeText($_GET['klient']) . "'";
        }
        if (isset($_GET['przewoznik']) && !empty($_GET['przewoznik'])) {
            $warunki .= " AND przewoznik = '" . sanitizeText($_GET['przewoznik']) . "'";
        }
        if (isset($_GET['samochod']) && !empty($_GET['samochod'])) {
            $warunki .= " AND sam_nr_rej = '" . sanitizeText($_GET['samochod']) . "'";
        }
        if (isset($_GET['naczepa']) && !empty($_GET['naczepa'])) {
            $warunki .= " AND nacz_nr_rej = '" . sanitizeText($_GET['naczepa']) . "'";
        }
        if (isset($_GET['kierowca']) && !empty($_GET['kierowca'])) {
            $warunki .= " AND kierowca = '" . sanitizeText($_GET['kierowca']) . "'";
        }
        if (isset($_GET['spedytor']) && !empty($_GET['spedytor'])) {
            $warunki .= " AND spedytorzy = '%" . sanitizeText($_GET['spedytor']) . "%'";
        }
    }
    
//    if (substr($conditions, 1, 3) === 'AND') {
//        $conditions = substr($conditions, 5);
//    }
    
    return $warunki;
}
