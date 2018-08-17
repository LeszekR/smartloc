<?php

session_start();

$ROOT = str_replace('//', '/', htmlspecialchars($_SERVER['DOCUMENT_ROOT']));
require $ROOT . './src/php/database/database_ready_functions.php';


//------------------------------------------------------------------------------
$grupa_id = $_SESSION['grupa_id'];


$data = '';
if ($grupa_id === 1 || $grupa_id === 2 || $grupa_id === 3 || $grupa_id === 4) {
    $data = dajComboZlecZamkn($grupa_id);
}
else {
    exit(1);
}

sendHttp(makeJson($data, 'comboZlecZamkn'));

//------------------------------------------------------------------------------
// pobranie zestawu danych zależnych od grupy i firmy użytkownika
function dajComboZlecZamkn($grupa_id) {


    $guestIdArr = [$_SESSION['firma_id']];
    $selectByGuestId = '';
    $sql;

    switch ($grupa_id) {
        case 3:
            $selectByGuestId = ' AND klient_id = $1';
            break;

        case 4:
            $selectByGuestId = ' AND przewoznik_id = $1';
            break;

        default:
            $guestIdArr = [];
    }


    // pobranie elementów dla comboboxów dla wybranego gościa lub wszytkich jeśli pobiera spedytor
    $comboTypy = explode(',', 'klient,przewoznik,sam_nr_rej,nacz_nr_rej,kierowca,spedytorzy');
    $daneCombo = [];
    $daneAssoc;
    $i;


    foreach ($comboTypy as $combo) {
        $daneAssoc = selOrdClosedCombo($combo, $selectByGuestId, $guestIdArr);
        $i = 0;

//        if (count($daneAssoc) === 1) {
//            $daneCombo[$combo] = [$daneAssoc];
//        }
//        else if ($daneAssoc) {
        if ($daneAssoc) {
            foreach ($daneAssoc as $da) {
                $daneCombo[$combo][$i] = $da[$combo];
                $i++;
            }
        }
    }


    // wydobycie pojedynczych inicjałów z par spedytorów pobranych z sl_samochod_zlecenie
    $spedytString = '';
    foreach ($daneCombo['spedytorzy'] as $spedPara) {
        if ($spedPara !== '') {
            $spedytString .= ' ' . $spedPara;
        }
    }
    $spedytArr = array_unique(explode(' ', substr($spedytString, 1)));
    sort($spedytArr);

    $daneCombo['spedytorzy'] = $spedytArr;
//    unset($daneCombo['spedytorzy']);

    return $daneCombo;
}
